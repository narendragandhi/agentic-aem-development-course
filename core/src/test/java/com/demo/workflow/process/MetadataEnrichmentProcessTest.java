package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetadataEnrichmentProcessTest {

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

    private MetadataEnrichmentProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() throws Exception {
        process = new MetadataEnrichmentProcess();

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
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/brand/product/photo.jpg");
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Unable to obtain ResourceResolver", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw WorkflowException when asset resource is null")
    void throwWhenAssetNotFound() {
        String assetPath = "/content/dam/brand/product/photo.jpg";
        lenient().when(workflowData.getPayload()).thenReturn(assetPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(assetPath)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Asset not found at path: " + assetPath));
    }

    @Test
    @DisplayName("Should return silently when metadata node is not found")
    void returnSilentlyWhenMetadataNodeNotFound() throws Exception {
        String assetPath = "/content/dam/brand/product/photo.jpg";
        lenient().when(workflowData.getPayload()).thenReturn(assetPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(assetPath)).thenReturn(assetResource);
        lenient().when(assetResource.getChild("jcr:content/metadata")).thenReturn(null);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        verify(resourceResolver, never()).commit();
    }

    @Test
    @DisplayName("Should enrich metadata and commit successfully for valid asset")
    void enrichMetadataSuccessfully() throws Exception {
        String assetPath = "/content/dam/brand/product/photo.jpg";
        Resource metadataResource = mock(Resource.class);
        ModifiableValueMap metadata = mock(ModifiableValueMap.class);
        ValueMap assetProps = mock(ValueMap.class);
        Resource jcrContent = mock(Resource.class);
        ValueMap contentProps = mock(ValueMap.class);

        lenient().when(workflowData.getPayload()).thenReturn(assetPath);
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.getResource(assetPath)).thenReturn(assetResource);
        lenient().when(assetResource.getChild("jcr:content/metadata")).thenReturn(metadataResource);
        lenient().when(metadataResource.adaptTo(ModifiableValueMap.class)).thenReturn(metadata);
        lenient().when(metadata.containsKey(anyString())).thenReturn(false);

        // Business rules: image mime type
        lenient().when(assetResource.getValueMap()).thenReturn(assetProps);
        lenient().when(assetProps.get("jcr:content/jcr:mimeType", String.class)).thenReturn("image/jpeg");
        lenient().when(assetResource.getName()).thenReturn("photo.jpg");
        lenient().when(assetResource.getPath()).thenReturn(assetPath);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        verify(metadata).put("dam:brand", "brand");
        verify(metadata).put("dam:productLine", "product");
        verify(metadata).put("dam:assetClass", "Image");
        verify(metadata).put("dc:titleGenerated", "Photo");
        verify(metadata).put("enriched", true);
        verify(metadata).put("enrichmentSource", "MetadataEnrichmentProcess");
        verify(resourceResolver).commit();
    }
}
