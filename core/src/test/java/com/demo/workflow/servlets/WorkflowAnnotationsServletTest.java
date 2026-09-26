package com.demo.workflow.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.ServletException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WorkflowAnnotationsServlet
 */
@ExtendWith({MockitoExtension.class, AemContextExtension.class})
class WorkflowAnnotationsServletTest {

    /**
     * The create path walks the resource tree with ResourceUtil.getOrCreateResource(),
     * which a bare Mockito ResourceResolver cannot satisfy. Those tests use a real
     * mock repository instead.
     */
    final AemContext context = new AemContext();

    private WorkflowAnnotationsServlet servlet;

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private SlingHttpServletResponse response;

    @Mock
    private ResourceResolver resourceResolver;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new WorkflowAnnotationsServlet();
        responseWriter = new StringWriter();
        // lenient: the AemContext-based tests write through context.response() instead
        lenient().when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    @Nested
    @DisplayName("GET Tests")
    class GetTests {

        @Test
        @DisplayName("Should return 400 when workflowId is missing")
        void doGetMissingWorkflowId() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn(null);
            when(request.getParameter("contentPath")).thenReturn("/content/test");

            servlet.doGet(request, response);

            verify(response).setStatus(400);
            assertTrue(responseWriter.toString().contains("Missing required parameters"));
        }

        @Test
        @DisplayName("Should return 400 when contentPath is missing")
        void doGetMissingContentPath() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn("wf-123");
            when(request.getParameter("contentPath")).thenReturn(null);

            servlet.doGet(request, response);

            verify(response).setStatus(400);
        }

        @Test
        @DisplayName("Should return empty annotations when resource not found")
        void doGetNoAnnotations() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn("wf-123");
            when(request.getParameter("contentPath")).thenReturn("/content/test");
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getResource(anyString())).thenReturn(null);

            servlet.doGet(request, response);

            verify(response).setContentType("application/json");
            String output = responseWriter.toString();
            assertTrue(output.contains("\"annotations\""));
            assertTrue(output.contains("[]"));
        }
    }

    @Nested
    @DisplayName("POST Tests")
    class PostTests {

        @Test
        @DisplayName("Should create annotations successfully")
        void doPostCreateAnnotations() throws ServletException, IOException {
            JsonObject body = new JsonObject();
            body.addProperty("workflowId", "wf-123");
            body.addProperty("contentPath", "/content/dam/test.png");
            body.add("annotations", new com.google.gson.JsonArray());

            context.request().setCharacterEncoding(StandardCharsets.UTF_8.name());
            context.request().setContent(body.toString().getBytes(StandardCharsets.UTF_8));

            servlet.doPost(context.request(), context.response());

            assertTrue(context.response().getOutputAsString().contains("\"success\":true"));
            assertNotNull(
                context.resourceResolver().getResource("/var/workflow/annotations/wf-123/dam_test.png"),
                "Annotations node should have been created");
        }

        @Test
        @DisplayName("Should return 500 on persistence error")
        void doPostPersistenceError() throws ServletException, IOException {
            JsonObject body = new JsonObject();
            body.addProperty("workflowId", "wf-123");
            body.addProperty("contentPath", "/content/dam/test.png");
            body.add("annotations", new com.google.gson.JsonArray());

            BufferedReader reader = new BufferedReader(new StringReader(body.toString()));
            when(request.getReader()).thenReturn(reader);
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getResource(anyString())).thenReturn(null);
            when(resourceResolver.create(any(), anyString(), any()))
                .thenThrow(new org.apache.sling.api.resource.PersistenceException("test error"));

            servlet.doPost(request, response);

            verify(response).setStatus(500);
        }
    }
}
