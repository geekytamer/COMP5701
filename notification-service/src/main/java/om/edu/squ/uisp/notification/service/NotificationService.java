package om.edu.squ.uisp.notification.service;

import om.edu.squ.uisp.notification.event.NotificationEvent;
import om.edu.squ.uisp.notification.model.Notification;
import om.edu.squ.uisp.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Handles every incoming event the same way, whatever transport delivered it
 * (REST today; a message-broker listener can call {@link #handle} later).
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;
    private final MessageComposer composer;
    private final NotificationSender sender;

    public NotificationService(NotificationRepository repository, MessageComposer composer, NotificationSender sender) {
        this.repository = repository;
        this.composer = composer;
        this.sender = sender;
    }

    public Notification handle(NotificationEvent event) {
        MessageComposer.Message msg = composer.compose(event);
        Notification n = repository.save(new Notification(event.studentId().trim().toUpperCase(), event.recipientEmail(),
                event.eventType(), event.sourceService(), msg.subject(), msg.body()));
        try {
            sender.send(n);
            n.markSent();
        } catch (RuntimeException e) {
            log.warn("Delivery of notification {} failed: {}", n.getId(), e.getMessage());
            n.markFailed();
        }
        return repository.save(n);
    }

    public List<Notification> forStudent(String studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId.trim().toUpperCase());
    }

    public Optional<Notification> find(Long id) {
        return repository.findById(id);
    }
}
