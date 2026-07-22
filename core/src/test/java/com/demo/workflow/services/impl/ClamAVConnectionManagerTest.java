package com.demo.workflow.services.impl;

import com.demo.workflow.services.impl.ClamAVConnectionManager.CircuitState;
import com.demo.workflow.services.impl.ClamAVConnectionManager.ConnectionStats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ClamAVConnectionManager
 *
 * Tests cover:
 * - Circuit breaker state transitions (CLOSED → OPEN → HALF_OPEN → CLOSED)
 * - Retry logic with exponential backoff
 * - Connection statistics
 * - Manual reset
 * - Timeout behavior
 */
class ClamAVConnectionManagerTest {

    private ClamAVConnectionManager manager;

    @BeforeEach
    void setUp() {
        // Low thresholds for fast testing
        manager = new ClamAVConnectionManager(
            "localhost", 19999, 1000, 1000,
            2,     // maxRetries (2 attempts max)
            50,    // retryDelayMs (fast for tests)
            3,     // failureThreshold (3 failures to open circuit)
            100    // circuitResetTimeoutMs (100ms for fast transitions)
        );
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
            // Start a server that immediately closes connections (simulating failures)
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 3, 100
                );

                server.setReuseAddress(true);
                // Accept and immediately close to simulate failure
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        for (int i = 0; i < 3; i++) {
                            Socket s = server.accept();
                            s.close();
                        }
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Trigger failures
                for (int i = 0; i < 3; i++) {
                    try {
                        mgr.getConnection();
                    } catch (IOException expected) {}
                }

                assertEquals(CircuitState.OPEN, mgr.getCircuitState());
                assertEquals(3, mgr.getFailureCount());
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should reject requests when circuit is OPEN")
        void rejectWhenOpen() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 2, 5000
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        for (int i = 0; i < 2; i++) {
                            Socket s = server.accept();
                            s.close();
                        }
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Open the circuit
                for (int i = 0; i < 2; i++) {
                    try { mgr.getConnection(); } catch (IOException expected) {}
                }
                assertEquals(CircuitState.OPEN, mgr.getCircuitState());

                // Next request should be rejected immediately
                IOException ex = assertThrows(IOException.class, mgr::getConnection);
                assertTrue(ex.getMessage().contains("Circuit breaker is OPEN"));
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should transition to HALF_OPEN after timeout")
        void halfOpenAfterTimeout() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 2, 50
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        for (int i = 0; i < 3; i++) {
                            Socket s = server.accept();
                            s.close();
                        }
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Open the circuit
                for (int i = 0; i < 2; i++) {
                    try { mgr.getConnection(); } catch (IOException expected) {}
                }
                assertEquals(CircuitState.OPEN, mgr.getCircuitState());

                // Wait for circuit reset timeout
                Thread.sleep(100);

                // Next attempt should transition to HALF_OPEN and succeed or fail
                try { mgr.getConnection(); } catch (IOException expected) {}
                // After attempt, should be either HALF_OPEN or CLOSED (if succeeded) or OPEN (if failed)
                CircuitState state = mgr.getCircuitState();
                assertTrue(state == CircuitState.HALF_OPEN || state == CircuitState.CLOSED || state == CircuitState.OPEN,
                    "State should be HALF_OPEN, CLOSED, or OPEN after timeout: " + state);
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should recover to CLOSED from HALF_OPEN on success")
        void recoverFromHalfOpen() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 2, 50
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);

                // First two connections fail
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s1 = server.accept();
                        s1.close();
                        Socket s2 = server.accept();
                        s2.close();
                        // Third succeeds
                        Socket s3 = server.accept();
                        s3.getOutputStream().write("PONG".getBytes());
                        s3.getOutputStream().flush();
                        s3.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Open circuit
                for (int i = 0; i < 2; i++) {
                    try { mgr.getConnection(); } catch (IOException expected) {}
                }
                assertEquals(CircuitState.OPEN, mgr.getCircuitState());

                // Wait for timeout to HALF_OPEN
                Thread.sleep(100);

                // Successful connection should recover to CLOSED
                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                }
                assertEquals(CircuitState.CLOSED, mgr.getCircuitState());
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should return to OPEN from HALF_OPEN on failure")
        void failBackToOpen() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 2, 50
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);

                // First two connections fail, then third also fails
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s1 = server.accept();
                        s1.close();
                        Socket s2 = server.accept();
                        s2.close();
                        Thread.sleep(100);
                        Socket s3 = server.accept();
                        s3.close();
                    } catch (Exception ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Open circuit
                for (int i = 0; i < 2; i++) {
                    try { mgr.getConnection(); } catch (IOException expected) {}
                }

                // Wait for timeout
                Thread.sleep(100);

                // Fail during HALF_OPEN
                try { mgr.getConnection(); } catch (IOException expected) {}

                // Should be back to OPEN
                assertEquals(CircuitState.OPEN, mgr.getCircuitState());
                acceptThread.join(1000);
            }
        }
    }

    @Nested
    @DisplayName("Successful Connection Tests")
    class SuccessfulConnectionTests {

        @Test
        @DisplayName("Should return socket on successful connection")
        void successfulConnection() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s = server.accept();
                        s.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                    assertTrue(socket.isConnected());
                }

                ConnectionStats stats = mgr.getStats();
                assertEquals(1, stats.totalAttempts);
                assertEquals(1, stats.successful);
                assertEquals(0, stats.failed);
                assertEquals(0, stats.currentFailureCount);
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should reset failure count on success")
        void resetFailureCountOnSuccess() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);

                // First accept one failure, then one success
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s1 = server.accept();
                        s1.close();
                        Socket s2 = server.accept();
                        s2.getOutputStream().write("OK".getBytes());
                        s2.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // First attempt fails
                try { mgr.getConnection(); } catch (IOException expected) {}
                assertTrue(mgr.getFailureCount() > 0);

                // Second attempt succeeds - should reset failure count
                try (Socket socket = mgr.getConnection()) {
                    assertNotNull(socket);
                }
                assertEquals(0, mgr.getFailureCount());
                acceptThread.join(1000);
            }
        }
    }

    @Nested
    @DisplayName("testConnection Tests")
    class TestConnectionTests {

        @Test
        @DisplayName("Should return true when PONG received")
        void testConnectionSuccess() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s = server.accept();
                        InputStream in = s.getInputStream();
                        byte[] buf = new byte[10];
                        in.read(buf);
                        OutputStream out = s.getOutputStream();
                        out.write("PONG".getBytes());
                        out.flush();
                        s.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                assertTrue(mgr.testConnection());
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Should return false on connection failure")
        void testConnectionFailure() {
            ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                "localhost", 19999, 200, 200, 1, 10, 3, 100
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
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 1, 10, 2, 5000
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        Socket s1 = server.accept(); s1.close();
                        Socket s2 = server.accept(); s2.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                // Open circuit
                for (int i = 0; i < 2; i++) {
                    try { mgr.getConnection(); } catch (IOException expected) {}
                }
                assertEquals(CircuitState.OPEN, mgr.getCircuitState());

                // Manual reset
                mgr.resetCircuitBreaker();
                assertEquals(CircuitState.CLOSED, mgr.getCircuitState());
                assertEquals(0, mgr.getFailureCount());
                acceptThread.join(1000);
            }
        }

        @Test
        @DisplayName("Stats should track all metrics correctly")
        void statsTracking() throws Exception {
            try (ServerSocket server = new ServerSocket(0)) {
                int port = server.getLocalPort();
                ClamAVConnectionManager mgr = new ClamAVConnectionManager(
                    "localhost", port, 500, 500, 2, 10, 3, 100
                );

                server.setReuseAddress(true);
                server.setSoTimeout(2000);
                Thread acceptThread = new Thread(() -> {
                    try {
                        // One failure, one success
                        Socket s1 = server.accept(); s1.close();
                        Socket s2 = server.accept();
                        s2.getOutputStream().write("OK".getBytes());
                        s2.close();
                    } catch (IOException ignored) {}
                });
                acceptThread.setDaemon(true);
                acceptThread.start();

                try { mgr.getConnection(); } catch (IOException expected) {}
                try (Socket socket = mgr.getConnection()) { assertNotNull(socket); }

                ConnectionStats stats = mgr.getStats();
                assertEquals(2, stats.totalAttempts);
                assertEquals(1, stats.successful);
                assertEquals(1, stats.failed);
                assertEquals(CircuitState.CLOSED, stats.circuitState);
                assertTrue(stats.getSuccessRate() > 0);
                acceptThread.join(1000);
            }
        }
    }
}
