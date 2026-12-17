package om.edu.squ.uisp.notification.controller;

import om.edu.squ.uisp.notification.event.NotificationEvent;
import om.edu.squ.uisp.notification.model.Notification;
import om.edu.squ.uisp.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    /** Any service publishes events here (registration, payment...). */
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Notification publish(@Valid @RequestBody NotificationEvent event) {
        return service.handle(event);
    }

    @GetMapping
    public List<Notification> byStudent(@RequestParam String studentId) {
        return service.forStudent(studentId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notification> byId(@PathVariable Long id) {
        return ResponseEntity.of(service.find(id));
    }
}
