package om.edu.squ.uisp.notification.service;

import om.edu.squ.uisp.notification.event.NotificationEvent;
import org.springframework.stereotype.Component;

/** Turns an event into a human-readable subject and body. */
@Component
public class MessageComposer {

    public record Message(String subject, String body) {
    }

    public Message compose(NotificationEvent e) {
        String course = orDash(e.detail("courseCode"));
        String semester = orDash(e.detail("semester"));
        return switch (e.eventType()) {
            case REGISTRATION_CONFIRMED -> new Message(
                    "Registration confirmed: " + course,
                    "You are registered in " + course + " for " + semester
                            + ". Enrollment ID: " + orDash(e.detail("enrollmentId")) + ".");
            case REGISTRATION_REJECTED -> new Message(
                    "Registration rejected: " + course,
                    "Your registration in " + course + " for " + semester
                            + " was rejected. Reason: " + orDash(e.detail("reason")) + ".");
            case COURSE_DROPPED -> new Message(
                    "Course dropped: " + course,
                    "You have dropped " + course + " for " + semester + ".");
            case PAYMENT_RECEIVED -> new Message(
                    "Payment received",
                    "We received your payment of " + orDash(e.detail("amount"))
                            + " (ref " + orDash(e.detail("reference")) + "). Outstanding balance: "
                            + orDash(e.detail("outstandingBalance")) + ".");
            case BALANCE_DUE -> new Message(
                    "Outstanding balance",
                    "You have an outstanding balance of " + orDash(e.detail("outstandingBalance"))
                            + ". Please settle it to avoid a registration hold.");
        };
    }

    private static String orDash(String v) {
        return v == null || v.isBlank() ? "-" : v;
    }
}
