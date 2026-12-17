package om.edu.squ.uisp.notification.service;

import om.edu.squ.uisp.notification.model.Notification;

/** Delivery channel. Swap the implementation (SMTP, SMS...) without touching the rest. */
public interface NotificationSender {

    /** @throws RuntimeException if delivery fails */
    void send(Notification notification);
}
