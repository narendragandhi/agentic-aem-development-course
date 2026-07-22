package com.demo.workflow.process;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import com.adobe.granite.workflow.model.WorkflowNode;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import com.demo.workflow.services.NotificationService;
import org.apache.sling.api.resource.ResourceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationProcessTest {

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
    private NotificationService notificationService;

    @Mock
    private WorkflowModel workflowModel;

    @Mock
    private WorkflowNode workflowNode;

    private NotificationProcess process;
    private MetaDataMap workflowMetaData;
    private MetaDataMap processArgs;

    @BeforeEach
    void setUp() throws Exception {
        process = new NotificationProcess();

        workflowMetaData = new SimpleMetaDataMap();
        processArgs = new SimpleMetaDataMap();

        lenient().when(workItem.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workItem.getWorkflow()).thenReturn(workflow);
        lenient().when(workflow.getWorkflowData()).thenReturn(workflowData);
        lenient().when(workflowData.getMetaDataMap()).thenReturn(workflowMetaData);
        lenient().when(workflow.getId()).thenReturn("workflow-123");
        lenient().when(workflow.getInitiator()).thenReturn("admin");
        lenient().when(workflow.getWorkflowModel()).thenReturn(workflowModel);
        lenient().when(workflowModel.getTitle()).thenReturn("Approval Workflow");
        lenient().when(workItem.getNode()).thenReturn(workflowNode);
        lenient().when(workflowNode.getTitle()).thenReturn("Review Step");
    }

    private void injectNotificationService(NotificationService service) throws Exception {
        Field field = NotificationProcess.class.getDeclaredField("notificationService");
        field.setAccessible(true);
        field.set(process, service);
    }

    @Test
    @DisplayName("Should send notification via service when available")
    void sendNotificationViaService() throws Exception {
        injectNotificationService(notificationService);

        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        processArgs.put("notificationType", "revision_required");

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        verify(notificationService).sendNotification(
            eq(new String[]{"admin"}),
            contains("revision_required"),
            anyMap()
        );

        assertEquals("revision_required", workflowMetaData.get("lastNotificationType", String.class));
        assertNotNull(workflowMetaData.get("lastNotificationTime", Long.class));
    }

    @Test
    @DisplayName("Should fall back to logging when notificationService is null")
    void fallbackLoggingWhenServiceNull() throws Exception {
        injectNotificationService(null);

        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        processArgs.put("notificationType", "publish_success");

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        assertEquals("publish_success", workflowMetaData.get("lastNotificationType", String.class));
        assertNotNull(workflowMetaData.get("lastNotificationTime", Long.class));
    }

    @Test
    @DisplayName("Should determine recipients based on notification type")
    void determineRecipientsByType() throws Exception {
        injectNotificationService(notificationService);

        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        processArgs.put("notificationType", "publish_success");

        process.execute(workItem, workflowSession, processArgs);

        verify(notificationService).sendNotification(
            argThat(recipients -> recipients.length == 2
                && recipients[0].equals("admin")
                && recipients[1].equals("content-publishers@example.com")),
            anyString(),
            anyMap()
        );
    }

    @Test
    @DisplayName("Should use default notification type when not specified")
    void useDefaultNotificationType() throws Exception {
        injectNotificationService(notificationService);

        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);

        assertDoesNotThrow(() ->
            process.execute(workItem, workflowSession, processArgs)
        );

        verify(notificationService).sendNotification(
            eq(new String[]{"admin"}),
            contains("default"),
            anyMap()
        );

        assertEquals("default", workflowMetaData.get("lastNotificationType", String.class));
    }

    @Test
    @DisplayName("Should store notification metadata after successful send")
    void storeNotificationMetadata() throws Exception {
        injectNotificationService(notificationService);

        String payloadPath = "/content/mysite/page1";
        lenient().when(workflowData.getPayload()).thenReturn(payloadPath);
        processArgs.put("notificationType", "asset_processed");

        process.execute(workItem, workflowSession, processArgs);

        assertEquals("asset_processed", workflowMetaData.get("lastNotificationType", String.class));
        assertNotNull(workflowMetaData.get("lastNotificationTime", Long.class));
    }
}
