package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import com.adobe.granite.workflow.model.WorkflowModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkflowDelegationProcessTest {

    @Mock
    private WorkItem workItem;

    @Mock
    private WorkflowSession workflowSession;

    @Mock
    private Workflow workflow;

    @Mock
    private WorkflowData workflowData;

    @Mock
    private WorkflowModel workflowModel;

    @Mock
    private WorkflowData delegateWorkflowData;

    @Mock
    private Workflow delegateWorkflow;

    private WorkflowDelegationProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap delegateMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() {
        process = new WorkflowDelegationProcess();

        workflowMetaData = new SimpleMetaDataMap();
        delegateMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/test-asset.pdf");
        lenient().when(workflow.getInitiator()).thenReturn("admin");
        lenient().when(workflow.getWorkflowModel()).thenReturn(workflowModel);
        lenient().when(workflowModel.getId()).thenReturn("/etc/workflow/models/current-model");
        lenient().when(workflowSession.newWorkflowData(anyString(), anyString())).thenReturn(delegateWorkflowData);
        lenient().when(delegateWorkflowData.getMetaDataMap()).thenReturn(delegateMetaData);
    }

    @Test
    @DisplayName("Should throw WorkflowException when delegateModelPath is null")
    void throwWhenDelegateModelPathNull() {
        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Delegate workflow model path is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw WorkflowException when delegateModelPath is empty")
    void throwWhenDelegateModelPathEmpty() {
        processArgs.put("delegateModel", "");

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Delegate workflow model path is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw WorkflowException when delegate model not found")
    void throwWhenModelNotFound() throws WorkflowException {
        processArgs.put("delegateModel", "/etc/workflow/models/nonexistent");
        lenient().when(workflowSession.getModel("/etc/workflow/models/nonexistent")).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertTrue(exception.getMessage().contains("Delegate workflow model not found"));
    }

    @Test
    @DisplayName("Should delegate workflow and store delegatedWorkflowId in metadata")
    void delegateWorkflowAndStoreId() throws WorkflowException {
        processArgs.put("delegateModel", "/etc/workflow/models/approval-model");
        lenient().when(workflowSession.getModel("/etc/workflow/models/approval-model")).thenReturn(workflowModel);
        lenient().when(workflowSession.startWorkflow(any(), any())).thenReturn(delegateWorkflow);
        lenient().when(delegateWorkflow.getId()).thenReturn("delegate-wf-123");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("delegate-wf-123", workflowMetaData.get("delegatedWorkflowId", String.class));
        assertEquals("/etc/workflow/models/approval-model", workflowMetaData.get("delegatedWorkflowModel", String.class));
    }

    @Test
    @DisplayName("Should copy metadata when copyMetadata is true")
    void copyMetadataToDelegate() throws WorkflowException {
        processArgs.put("delegateModel", "/etc/workflow/models/approval-model");
        processArgs.put("copyMetadata", true);
        workflowMetaData.put("existingKey", "existingValue");

        lenient().when(workflowSession.getModel("/etc/workflow/models/approval-model")).thenReturn(workflowModel);
        lenient().when(workflowSession.startWorkflow(any(), any())).thenReturn(delegateWorkflow);
        lenient().when(delegateWorkflow.getId()).thenReturn("delegate-wf-456");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("existingValue", delegateMetaData.get("existingKey", String.class));
        assertEquals("admin", delegateMetaData.get("originalInitiator", String.class));
    }

    @Test
    @DisplayName("Should terminate current workflow when terminateCurrent is true")
    void terminateCurrentWorkflow() throws WorkflowException {
        processArgs.put("delegateModel", "/etc/workflow/models/approval-model");
        processArgs.put("terminateCurrent", true);
        lenient().when(workflowSession.getModel("/etc/workflow/models/approval-model")).thenReturn(workflowModel);
        lenient().when(workflowSession.startWorkflow(any(), any())).thenReturn(delegateWorkflow);
        lenient().when(delegateWorkflow.getId()).thenReturn("delegate-wf-789");

        process.execute(workItem, workflowSession, processArgs);

        verify(workflowSession).terminateWorkflow(workflow);
    }
}
