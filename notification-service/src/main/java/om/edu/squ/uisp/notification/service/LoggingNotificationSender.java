package om.edu.squ.uisp.notification.service;

import om.edu.squ.uisp.notification.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Default sender for the demo: writes the "email" to the log instead of a real mail server. */
@Component
public class LoggingNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationSender.class);

    @Override
    public void send(Notification n) {
        log.info("EMAIL to={} student={} subject=\"{}\"\n{}",
                n.getRecipientEmail() == null ? "(none)" : n.getRecipientEmail(),
                n.getStudentId(), n.getSubject(), n.getBody());
    }
}
