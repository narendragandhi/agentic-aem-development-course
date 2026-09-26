package com.demo.workflow.servlets;

import com.google.gson.JsonObject;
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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WorkflowCommentsServlet
 */
@ExtendWith(MockitoExtension.class)
class WorkflowCommentsServletTest {

    private WorkflowCommentsServlet servlet;

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private SlingHttpServletResponse response;

    @Mock
    private ResourceResolver resourceResolver;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new WorkflowCommentsServlet();
        responseWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    @Nested
    @DisplayName("GET Tests")
    class GetTests {

        @Test
        @DisplayName("Should return 400 when workflowId is missing")
        void doGetMissingWorkflowId() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn(null);

            servlet.doGet(request, response);

            verify(response).setStatus(400);
            assertTrue(responseWriter.toString().contains("Missing workflowId"));
        }

        @Test
        @DisplayName("Should return empty comments when workflow folder not found")
        void doGetNoComments() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn("wf-123");
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getResource(anyString())).thenReturn(null);

            servlet.doGet(request, response);

            verify(response).setContentType("application/json");
            String output = responseWriter.toString();
            assertTrue(output.contains("\"comments\""));
        }

        @Test
        @DisplayName("Should return comments from workflow folder")
        void doGetWithComments() throws ServletException, IOException {
            when(request.getParameter("workflowId")).thenReturn("wf-123");
            when(request.getResourceResolver()).thenReturn(resourceResolver);

            Resource workflowFolder = mock(Resource.class);
            when(resourceResolver.getResource("/var/workflow/comments/wf-123"))
                .thenReturn(workflowFolder);

            Resource commentResource = mock(Resource.class);
            when(commentResource.getName()).thenReturn("comment-123");
            ValueMap props = mock(ValueMap.class);
            when(commentResource.getValueMap()).thenReturn(props);
            when(props.get("content", "")).thenReturn("Test comment");
            when(props.get("authorId", "")).thenReturn("admin");
            when(props.get("authorName", "Unknown")).thenReturn("Admin");
            when(props.get("authorRole", "User")).thenReturn("Reviewer");
            when(props.get("resolved", false)).thenReturn(false);
            when(props.get("edited", false)).thenReturn(false);
            when(props.get("parentId", String.class)).thenReturn(null);
            when(props.get("created", Calendar.class)).thenReturn(null);

            ArrayList<Resource> children = new ArrayList<>();
            children.add(commentResource);
            when(workflowFolder.getChildren()).thenReturn(children);

            servlet.doGet(request, response);

            String output = responseWriter.toString();
            assertTrue(output.contains("comment-123"));
            assertTrue(output.contains("Test comment"));
        }
    }

    @Nested
    @DisplayName("POST Tests")
    class PostTests {

        /**
         * doPost() routes on the suffix: no suffix means "create a comment".
         * Without this stub the servlet NPEs before any of the assertions below.
         */
        @BeforeEach
        void stubPathInfo() {
            when(request.getRequestPathInfo())
                .thenReturn(mock(org.apache.sling.api.request.RequestPathInfo.class));
        }

        @Test
        @DisplayName("Should create a comment successfully")
        void doPostCreateComment() throws ServletException, IOException {
            JsonObject body = new JsonObject();
            body.addProperty("workflowId", "wf-123");
            body.addProperty("content", "Looks good!");

            BufferedReader reader = new BufferedReader(new StringReader(body.toString()));
            when(request.getReader()).thenReturn(reader);
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getUserID()).thenReturn("admin");

            Resource commentsFolder = mock(Resource.class);
            when(resourceResolver.getResource("/var/workflow/comments/wf-123"))
                .thenReturn(commentsFolder);
            when(resourceResolver.create(eq(commentsFolder), anyString(), any()))
                .thenReturn(mock(Resource.class));

            servlet.doPost(request, response);

            String output = responseWriter.toString();
            assertTrue(output.contains("\"id\""));
            verify(resourceResolver).commit();
        }

        @Test
        @DisplayName("Should return 500 on persistence error")
        void doPostPersistenceError() throws ServletException, IOException {
            JsonObject body = new JsonObject();
            body.addProperty("workflowId", "wf-123");
            body.addProperty("content", "Test");

            BufferedReader reader = new BufferedReader(new StringReader(body.toString()));
            when(request.getReader()).thenReturn(reader);
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getResource(anyString())).thenReturn(null);
            when(resourceResolver.getResource("/var/workflow/comments/wf-123"))
                .thenReturn(mock(Resource.class));
            when(resourceResolver.create(any(), anyString(), any()))
                .thenThrow(new org.apache.sling.api.resource.PersistenceException("test"));

            servlet.doPost(request, response);

            verify(response).setStatus(500);
        }
    }

    @Nested
    @DisplayName("DELETE Tests")
    class DeleteTests {

        @Test
        @DisplayName("Should return 400 when comment ID is missing")
        void doDeleteMissingId() throws ServletException, IOException {
            when(request.getRequestPathInfo()).thenReturn(mock(org.apache.sling.api.request.RequestPathInfo.class));
            when(request.getRequestPathInfo().getSuffix()).thenReturn(null);

            servlet.doDelete(request, response);

            verify(response).setStatus(400);
        }

        @Test
        @DisplayName("Should return 404 when comment not found")
        void doDeleteCommentNotFound() throws ServletException, IOException {
            when(request.getRequestPathInfo()).thenReturn(mock(org.apache.sling.api.request.RequestPathInfo.class));
            when(request.getRequestPathInfo().getSuffix()).thenReturn("/comment-999");
            when(request.getResourceResolver()).thenReturn(resourceResolver);
            when(resourceResolver.getResource("/var/workflow/comments")).thenReturn(null);

            servlet.doDelete(request, response);

            verify(response).setStatus(404);
        }
    }
}
