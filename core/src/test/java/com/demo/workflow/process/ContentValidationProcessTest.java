package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentValidationProcessTest {

    @Mock
    private WorkItem workItem;

    @Mock
    private WorkflowSession workflowSession;

    @Mock
    private Workflow workflow;

    @Mock
    private WorkflowData workflowData;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Resource resource;

    @Mock
    private Resource jcrContentResource;

    private ContentValidationProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() throws Exception {
        process = new ContentValidationProcess();

        workflowMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
    }

    @Test
    @DisplayName("Should throw WorkflowException when ResourceResolver is null")
    void throwWhenNoResourceResolver() {
        lenient().when(workflowData.getPayload()).thenReturn("/content/mysite/page1");
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Unable to obtain ResourceResolver", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw WorkflowException when content resource is null")
    void throwWhenContentNotFound() {
        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(payloadPath)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Content not found at path: " + payloadPath));
    }

    @Test
    @DisplayName("Should pass validation when content has valid title and description")
    void passValidationWithValidContent() {
        String payloadPath = "/content/mysite/page1";
        ValueMap properties = mock(ValueMap.class);
        ValueMap contentProps = mock(ValueMap.class);

        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(payloadPath)).thenReturn(resource);
        lenient().when(resource.getValueMap()).thenReturn(properties);
        lenient().when(properties.get("jcr:title", String.class)).thenReturn("Page Title");
        lenient().when(properties.get("jcr:description", String.class)).thenReturn(
            "This is a sufficiently long description that meets the minimum character requirement for validation."
        );
        lenient().when(resource.getChild("jcr:content")).thenReturn(jcrContentResource);
        lenient().when(jcrContentResource.getValueMap()).thenReturn(contentProps);
        lenient().when(contentProps.containsKey("cq:lastModified")).thenReturn(true);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("true", workflowMetaData.get("validationPassed", String.class));
        assertEquals("ContentValidationProcess", workflowMetaData.get("validatedBy", String.class));
    }

    @Test
    @DisplayName("Should throw WorkflowException when title is missing")
    void failValidationWhenTitleMissing() {
        String payloadPath = "/content/mysite/page1";
        ValueMap properties = mock(ValueMap.class);

        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(payloadPath)).thenReturn(resource);
        lenient().when(resource.getValueMap()).thenReturn(properties);
        lenient().when(properties.get("jcr:title", String.class)).thenReturn(null);
        lenient().when(properties.get("jcr:description", String.class)).thenReturn(
            "This is a sufficiently long description that meets the minimum character requirement for validation."
        );
        lenient().when(resource.getChild("jcr:content")).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Content validation failed"));
        assertTrue(exception.getMessage().contains("Title is required"));
        assertEquals("false", workflowMetaData.get("validationPassed", String.class));
    }

    @Test
    @DisplayName("Should throw WorkflowException when description is too short")
    void failValidationWhenDescriptionShort() {
        String payloadPath = "/content/mysite/page1";
        ValueMap properties = mock(ValueMap.class);

        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(payloadPath)).thenReturn(resource);
        lenient().when(resource.getValueMap()).thenReturn(properties);
        lenient().when(properties.get("jcr:title", String.class)).thenReturn("Page Title");
        lenient().when(properties.get("jcr:description", String.class)).thenReturn("Short");
        lenient().when(resource.getChild("jcr:content")).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Content validation failed"));
        assertTrue(exception.getMessage().contains("Description must be at least 50 characters"));
        assertEquals("false", workflowMetaData.get("validationPassed", String.class));
    }
}
