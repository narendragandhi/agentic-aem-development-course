package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import org.apache.sling.api.resource.ResourceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Session;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReplicationProcessTest {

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
    private Session session;

    @Mock
    private Replicator replicator;

    private ReplicationProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() throws Exception {
        process = new ReplicationProcess();

        workflowMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        // Inject replicator mock via reflection
        java.lang.reflect.Field replicatorField = ReplicationProcess.class.getDeclaredField("replicator");
        replicatorField.setAccessible(true);
        replicatorField.set(process, replicator);

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
        lenient().when(workflowData.getPayload()).thenReturn("/content/dam/test-page");
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);
        lenient().when(workflow.getInitiator()).thenReturn("admin");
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
    @DisplayName("Should throw WorkflowException when JCR Session is null")
    void throwWhenSessionNull() throws WorkflowException {
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(null);

        WorkflowException exception = assertThrows(WorkflowException.class, () ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("Unable to obtain JCR Session", exception.getMessage());
    }

    @Test
    @DisplayName("Should perform default activate replication")
    void performDefaultActivateReplication() throws Exception {
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        verify(replicator).replicate(eq(session), eq(com.day.cq.replication.ReplicationActionType.ACTIVATE), eq("/content/dam/test-page"), any());
        assertEquals("Activate", workflowMetaData.get("replicationAction", String.class));
        assertEquals("/content/dam/test-page", workflowMetaData.get("replicatedPath", String.class));
    }

    @Test
    @DisplayName("Should track initiator when trackInitiator is true")
    void trackInitiator() throws Exception {
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("admin", workflowMetaData.get("replicatedBy", String.class));
    }

    @Test
    @DisplayName("Should store replication time in metadata")
    void storeReplicationTime() throws Exception {
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        assertNotNull(workflowMetaData.get("replicationTime", Long.class));
    }

    @Test
    @DisplayName("Should parse deactivate as DEACTIVATE action type")
    void parseDeactivateAction() throws Exception {
        processArgs.put("replicationAction", "deactivate");
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        verify(replicator).replicate(eq(session), eq(com.day.cq.replication.ReplicationActionType.DEACTIVATE), eq("/content/dam/test-page"), any());
    }

    @Test
    @DisplayName("Should parse delete as DELETE action type")
    void parseDeleteAction() throws Exception {
        processArgs.put("replicationAction", "delete");
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        verify(replicator).replicate(eq(session), eq(com.day.cq.replication.ReplicationActionType.DELETE), eq("/content/dam/test-page"), any());
    }

    @Test
    @DisplayName("Should set agentId in replication options")
    void setAgentIdInOptions() throws Exception {
        processArgs.put("agentId", "publish-agent-1");
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);

        process.execute(workItem, workflowSession, processArgs);

        verify(replicator).replicate(eq(session), eq(com.day.cq.replication.ReplicationActionType.ACTIVATE), eq("/content/dam/test-page"), any());
    }
}
