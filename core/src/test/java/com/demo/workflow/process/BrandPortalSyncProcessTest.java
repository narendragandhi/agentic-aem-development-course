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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrandPortalSyncProcessTest {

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

    private BrandPortalSyncProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() {
        process = new BrandPortalSyncProcess();

        workflowMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/approved/test-image.jpg");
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
        String assetPath = "/content/dam/approved/nonexistent.jpg";
        lenient().when(workflowData.getPayload()).thenReturn(assetPath);
        lenient().when(resourceResolver.getResource(assetPath)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Asset not found"));
    }

    @Test
    @DisplayName("Should return silently when resource is not a DAM asset")
    void returnSilentlyWhenNotAsset() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/approved/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(null);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }

    @Test
    @DisplayName("Should set VALIDATION_FAILED when asset is missing title")
    void setValidationFailedWhenMissingTitle() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/approved/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.getMetadataValue("dc:title")).thenReturn("");
        lenient().when(asset.getPath()).thenReturn("/content/dam/approved/test-image.jpg");
        lenient().when(asset.getMetadataValue("xmpRights:UsageTerms")).thenReturn("public use");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("VALIDATION_FAILED", workflowMetaData.get("brandPortalSyncStatus", String.class));
    }

    @Test
    @DisplayName("Should return VALIDATION_FAILED when asset not in approved folder")
    void setValidationFailedWhenNotInApprovedFolder() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/drafts/test-image.jpg")).thenReturn(assetResource);
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/drafts/test-image.jpg");
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.getMetadataValue("dc:title")).thenReturn("Test Title");
        lenient().when(asset.getPath()).thenReturn("/content/dam/drafts/test-image.jpg");
        lenient().when(asset.getMetadataValue("xmpRights:UsageTerms")).thenReturn("public use");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("VALIDATION_FAILED", workflowMetaData.get("brandPortalSyncStatus", String.class));
    }

    @Test
    @DisplayName("Should return VALIDATION_FAILED when usage terms are internal only")
    void setValidationFailedWhenInternalOnly() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/approved/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.getMetadataValue("dc:title")).thenReturn("Test Title");
        lenient().when(asset.getPath()).thenReturn("/content/dam/approved/test-image.jpg");
        lenient().when(asset.getMetadataValue("xmpRights:UsageTerms")).thenReturn("internal only");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("VALIDATION_FAILED", workflowMetaData.get("brandPortalSyncStatus", String.class));
    }

    @Test
    @DisplayName("Should complete full sync without exception for valid asset")
    void completeFullSyncForValidAsset() throws WorkflowException {
        lenient().when(resourceResolver.getResource("/content/dam/approved/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.getMetadataValue("dc:title")).thenReturn("Test Title");
        lenient().when(asset.getPath()).thenReturn("/content/dam/approved/test-image.jpg");
        lenient().when(asset.getMetadataValue("xmpRights:UsageTerms")).thenReturn("public use");

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }

    @Test
    @DisplayName("Should skip validation when validateMetadata is false")
    void skipValidationWhenDisabled() throws WorkflowException {
        processArgs.put("validateMetadata", false);
        lenient().when(resourceResolver.getResource("/content/dam/approved/test-image.jpg")).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );
    }
}
