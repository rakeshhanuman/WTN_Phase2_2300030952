package com.eventpulse.notification.controller;

import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.notification.entity.NotificationLog;
import com.eventpulse.notification.repository.NotificationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    public record BroadcastRequest(@NotBlank String recipientEmail, @NotBlank String subject, @NotBlank String message, String channel) {}

    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/my")
    public List<NotificationLog> myNotifications(@AuthenticationPrincipal AuthenticatedUser user) {
        return repo.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(user.email());
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public List<NotificationLog> allNotifications() {
        return repo.findTop100ByOrderByCreatedAtDesc();
    }

    @PatchMapping("/{id}/read")
    public NotificationLog markRead(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        NotificationLog n = repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notification not found."));
        if (!user.hasAnyRole("ADMIN") && !n.getRecipientEmail().equalsIgnoreCase(user.email())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed.");
        }
        n.setReadFlag(true);
        return repo.save(n);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public NotificationLog send(@Valid @RequestBody BroadcastRequest req) {
        NotificationLog n = new NotificationLog();
        n.setRecipientEmail(req.recipientEmail().trim());
        n.setChannel(req.channel() != null ? req.channel() : "EMAIL");
        n.setEventTopic("organizer.announcement");
        n.setSubject(req.subject().trim());
        n.setMessage(req.message().trim());
        return repo.save(n);
    }
}
