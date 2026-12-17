package om.edu.squ.uisp.registration.client;

import om.edu.squ.uisp.registration.dto.NotificationEventDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications/events")
    void publish(@RequestBody NotificationEventDto event);
}
