package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import com.day.cq.dam.api.Asset;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WatermarkProcessTest {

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
    private Resource assetResource;

    @Mock
    private Asset asset;

    private WatermarkProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() {
        process = new WatermarkProcess();

        workflowMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/test-image.jpg");
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
    }

    @Test
    @DisplayName("Should throw WorkflowException when ResourceResolver is null")
    void throwWhenNoResourceResolver() throws WorkflowException {
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Unable to obtain ResourceResolver", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw WorkflowException when asset resource is not found")
    void throwWhenAssetResourceNotFound() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/test-image.jpg")).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Asset not found"));
    }

    @Test
    @DisplayName("Should return silently when resource is not a DAM asset")
    void returnSilentlyWhenNotAsset() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(null);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }

    @Test
    @DisplayName("Should return silently when watermark path is null and no renditions")
    void returnSilentlyWhenWatermarkPathNull() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.listRenditions()).thenReturn(Collections.emptyIterator());

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }

    @Test
    @DisplayName("Should match rendition pattern with glob pattern")
    void matchRenditionPattern() throws Exception {
        Method matchesMethod = WatermarkProcess.class.getDeclaredMethod("matchesPattern", String.class, String.class);
        matchesMethod.setAccessible(true);

        assertTrue((boolean) matchesMethod.invoke(process, "cq5dam.web.1280.1280.jpeg", "cq5dam.web.*"));
        assertTrue((boolean) matchesMethod.invoke(process, "cq5dam.web.800.600.png", "cq5dam.web.*"));
        assertFalse((boolean) matchesMethod.invoke(process, "cq5dam.thumbnail.319.319.png", "cq5dam.web.*"));
        assertFalse((boolean) matchesMethod.invoke(process, "original.pdf", "cq5dam.web.*"));
    }

    @Test
    @DisplayName("Should return silently when watermark path resource is not found")
    void returnSilentlyWhenWatermarkResourceNotFound() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        processArgs.put("watermarkPath", "/content/dam/watermarks/logo.png");
        lenient().when(resourceResolver.getResource("/content/dam/watermarks/logo.png")).thenReturn(null);
        lenient().when(asset.listRenditions()).thenReturn(Collections.emptyIterator());

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }
}
