package om.edu.squ.uisp.registration.service;

import om.edu.squ.uisp.registration.client.NotificationClient;
import om.edu.squ.uisp.registration.dto.NotificationEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Sends events to Notification Service. Best effort: a notification outage must never
 * undo or block a registration, so failures are logged and swallowed.
 */
@Component
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);
    private static final String SOURCE = "registration-service";

    private final NotificationClient notificationClient;

    public NotificationPublisher(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void publish(String eventType, String studentId, String email, Map<String, String> details) {
        try {
            notificationClient.publish(new NotificationEventDto(eventType, SOURCE, studentId, email, details));
        } catch (RuntimeException e) {
            log.warn("Could not publish {} for student {}: {}", eventType, studentId, e.getMessage());
        }
    }
}
