package om.edu.squ.uisp.notification.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** An event published by another service (see docs/CONTRACTS.md section 5). */
public record NotificationEvent(
        @NotNull EventType eventType,
        @NotBlank String sourceService,
        @NotBlank String studentId,
        String recipientEmail,
        Map<String, String> details) {

    public String detail(String key) {
        return details == null ? null : details.get(key);
    }
}
