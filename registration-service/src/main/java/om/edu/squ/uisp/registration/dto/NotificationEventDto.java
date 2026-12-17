package om.edu.squ.uisp.registration.dto;

import java.util.Map;

/** Body for Notification Service's POST /api/notifications/events. */
public record NotificationEventDto(
        String eventType,
        String sourceService,
        String studentId,
        String recipientEmail,
        Map<String, String> details) {
}
