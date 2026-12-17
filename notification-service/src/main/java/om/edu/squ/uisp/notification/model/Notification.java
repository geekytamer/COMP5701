package om.edu.squ.uisp.notification.model;

import om.edu.squ.uisp.notification.event.EventType;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = @Index(columnList = "studentId"))
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentId;

    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    @Column(nullable = false)
    private String sourceService;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 2000)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant sentAt;

    protected Notification() {
        // for JPA
    }

    public Notification(String studentId, String recipientEmail, EventType eventType,
                        String sourceService, String subject, String body) {
        this.studentId = studentId;
        this.recipientEmail = recipientEmail;
        this.eventType = eventType;
        this.sourceService = sourceService;
        this.subject = subject;
        this.body = body;
        this.status = NotificationStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void markSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void markFailed() {
        this.status = NotificationStatus.FAILED;
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getRecipientEmail() { return recipientEmail; }
    public EventType getEventType() { return eventType; }
    public String getSourceService() { return sourceService; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public NotificationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSentAt() { return sentAt; }
}
