package com.demo.workflow.services.impl;

import com.demo.workflow.services.impl.ClamAVConnectionManager.CircuitState;
import com.demo.workflow.services.impl.ClamAVConnectionManager.ConnectionStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ClamAVConnectionManager
 *
 * Tests cover:
 * - Circuit breaker state transitions (CLOSED -> OPEN -> HALF_OPEN -> CLOSED)
 * - Retry logic with exponential backoff
 * - Connection statistics
 * - Manual reset
 * - Timeout behavior
 *
 * Failures are simulated with a dead port (connection refused), never by accepting
 * a connection and closing it: accept-then-close is a *successful* TCP connect from
 * the client's side, so it never reaches the failure path under test.
 */
class ClamAVConnectionManagerTest {

    private ClamAVConnectionManager manager;

    @BeforeEach
    void setUp() throws IOException {
        // Low thresholds for fast testing, pointed at a port nothing listens on
        manager = new ClamAVConnectionManager(
            "localhost", deadPort(), 1000, 1000,
            2,     // maxRetries (2 attempts max)
            50,    // retryDelayMs (fast for tests)
            3,     // failureThreshold (3 failures to open circuit)
            100    // circuitResetTimeoutMs (100ms for fast transitions)
        );
    }

    /**
     * Reserves an ephemeral port and releases it again, so connecting to it is
     * refused immediately - what a ClamAV outage looks like to the client.
     */
    private static int deadPort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            return probe.getLocalPort();
        }
    }

    /**
     * Brings a server up on a previously dead port and answers {@code count}
     * connections, optionally writing {@code reply} to each.
     */
    private static ServerSocket bringUp(int port, int count, String reply) throws IOException {
        ServerSocket server = new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), port));
        server.setSoTimeout(2000);

        Thread acceptThread = new Thread(() -> {
            try {
                for (int i = 0; i < count; i++) {
                    try (Socket s = server.accept()) {
                        if (reply != null) {
                            InputStream in = s.getInputStream();
                            in.read(new byte[16]);
                            OutputStream out = s.getOutputStream();
                            out.write(reply.getBytes());
                            out.flush();
                        }
                    }
                }
            } catch (IOException ignored) {
                // server closed or test finished
            }
        });
        acceptThread.setDaemon(true);
        acceptThread.start();
        return server;
    }

    /** Drives {@code times} failed connection attempts against a dead port. */
    private static void failTimes(ClamAVConnectionManager mgr, int times) {
        for (int i = 0; i < times; i++) {
            try {
                mgr.getConnection().close();
                fail("Expected connection to be refused");
            } catch (IOException expected) {
                // expected
            }
        }
    }

    @Nested
    @DisplayName("Initial State Tests")
    class InitialStateTests {

        @Test
        @DisplayName("Should start in CLOSED state")
        void initialState() {
            assertEquals(CircuitState.CLOSED, manager.getCircuitState());
        }

        @Test
        @DisplayName("Should start with zero failure count")
        void initialFailureCount() {
            assertEquals(0, manager.getFailureCount());
        }

        @Test
        @DisplayName("Should return correct initial stats")
        void initialStats() {
            ConnectionStats stats = manager.getStats();
            assertEquals(0, stats.totalAttempts);
            assertEquals(0, stats.successful);
            assertEquals(0, stats.failed);
            assertEquals(CircuitState.CLOSED, stats.circuitState);
            assertEquals(0, stats.currentFailureCount);
        }
    }

    @Nested
    @DisplayName("Circuit Breaker State Transitions")
    class CircuitBreakerTests {

        @Test
        @DisplayName("Should transition to OPEN after failure threshold reached")
        void openAfterThreshold() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 500, 500, 1, 10, 3, 100
            );

            failTimes(mgr, 3);

            assertEquals(CircuitState.OPEN, mgr.getCircuitState());
            assertEquals(3, mgr.getFailureCount());
        }

        @Test
        @DisplayName("Should reject requests when circuit is OPEN")
        void rejectWhenOpen() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 500, 500, 1, 10, 2, 5000
            );

            failTimes(mgr, 2);
            assertEquals(CircuitState.OPEN, mgr.getCircuitState());

            // Next request should be rejected immediately, without touching the socket
            IOException ex = assertThrows(IOException.class, mgr::getConnection);
            assertTrue(ex.getMessage().contains("Circuit breaker is OPEN"));
        }

        @Test
        @DisplayName("Should transition to HALF_OPEN after timeout")
        void halfOpenAfterTimeout() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 500, 500, 1, 10, 2, 50
            );

            failTimes(mgr, 2);
            assertEquals(CircuitState.OPEN, mgr.getCircuitState());

            // Wait for circuit reset timeout
            Thread.sleep(100);

            // The request is let through (HALF_OPEN) rather than short-circuited,
            // which is what distinguishes HALF_OPEN from OPEN externally
            IOException ex = assertThrows(IOException.class, mgr::getConnection);
            assertFalse(ex.getMessage().contains("Circuit breaker is OPEN"),
                "Request should have been attempted, not rejected: " + ex.getMessage());
        }

        @Test
        @DisplayName("Should recover to CLOSED from HALF_OPEN on success")
        void recoverFromHalfOpen() throws Exception {
            int port = deadPort();
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", port, 500, 500, 1, 10, 2, 50
            );

            failTimes(mgr, 2);
            assertEquals(CircuitState.OPEN, mgr.getCircuitState());

            // ClamAV comes back up, and the reset timeout elapses
            try (ServerSocket server = bringUp(port, 1, null)) {
                Thread.sleep(100);

                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                }
                assertEquals(CircuitState.CLOSED, mgr.getCircuitState());
            }
        }

        @Test
        @DisplayName("Should return to OPEN from HALF_OPEN on failure")
        void failBackToOpen() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 500, 500, 1, 10, 2, 50
            );

            failTimes(mgr, 2);

            // Wait for timeout, then fail the HALF_OPEN probe
            Thread.sleep(100);
            failTimes(mgr, 1);

            assertEquals(CircuitState.OPEN, mgr.getCircuitState());
        }
    }

    @Nested
    @DisplayName("Successful Connection Tests")
    class SuccessfulConnectionTests {

        @Test
        @DisplayName("Should return socket on successful connection")
        void successfulConnection() throws Exception {
            int port = deadPort();
            try (ServerSocket server = bringUp(port, 1, null)) {
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                    assertTrue(socket.isConnected());
                }

                ConnectionStats stats = mgr.getStats();
                assertEquals(1, stats.totalAttempts);
                assertEquals(1, stats.successful);
                assertEquals(0, stats.failed);
                assertEquals(0, stats.currentFailureCount);
            }
        }

        @Test
        @DisplayName("Should reset failure count on success")
        void resetFailureCountOnSuccess() throws Exception {
            int port = deadPort();
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", port, 500, 500, 2, 10, 3, 100
            );

            // First call fails (threshold is 3, so the circuit stays CLOSED)
            failTimes(mgr, 1);
            assertTrue(mgr.getFailureCount() > 0);

            // Second call succeeds once the server is up - should reset failure count
            try (ServerSocket server = bringUp(port, 1, null)) {
                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                }
                assertEquals(0, mgr.getFailureCount());
            }
        }
    }

    @Nested
    @DisplayName("testConnection Tests")
    class TestConnectionTests {

        @Test
        @DisplayName("Should return true when PONG received")
        void testConnectionSuccess() throws Exception {
            int port = deadPort();
            try (ServerSocket server = bringUp(port, 1, "PONG")) {
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                assertTrue(mgr.testConnection());
            }
        }

        @Test
        @DisplayName("Should return false on connection failure")
        void testConnectionFailure() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 200, 200, 1, 10, 3, 100
            );
            assertFalse(mgr.testConnection());
        }
    }

    @Nested
    @DisplayName("Reset and Stats Tests")
    class ResetAndStatsTests {

        @Test
        @DisplayName("Manual reset should restore CLOSED state")
        void manualReset() throws Exception {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", deadPort(), 500, 500, 1, 10, 2, 5000
            );

            failTimes(mgr, 2);
            assertEquals(CircuitState.OPEN, mgr.getCircuitState());

            mgr.resetCircuitBreaker();
            assertEquals(CircuitState.CLOSED, mgr.getCircuitState());
            assertEquals(0, mgr.getFailureCount());
        }

        @Test
        @DisplayName("Stats should track all metrics correctly")
        void statsTracking() throws Exception {
            int port = deadPort();
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", port, 500, 500, 2, 10, 3, 100
            );

            // One failed call, then one successful call. totalAttempts counts calls
            // to getConnection(), not the retries inside a single call.
            failTimes(mgr, 1);
            try (ServerSocket server = bringUp(port, 1, null)) {
                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                }
            }

            ConnectionStats stats = mgr.getStats();
            assertEquals(2, stats.totalAttempts);
            assertEquals(1, stats.successful);
            assertEquals(1, stats.failed);
            assertEquals(CircuitState.CLOSED, stats.circuitState);
            assertTrue(stats.getSuccessRate() > 0);
        }
    }
}
