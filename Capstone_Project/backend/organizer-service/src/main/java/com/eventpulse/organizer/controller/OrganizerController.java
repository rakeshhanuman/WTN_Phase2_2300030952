package com.eventpulse.organizer.controller;

import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.organizer.dto.OrganizerDtos.*;
import com.eventpulse.organizer.entity.OrganizerProfile;
import com.eventpulse.organizer.service.OrganizerReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organizer")
@PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
public class OrganizerController {
    private final OrganizerReportService service;

    public OrganizerController(OrganizerReportService service) {
        this.service = service;
    }

    @GetMapping("/profile")
    public OrganizerProfile getProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.getOrInitProfile(user);
    }

    @PutMapping("/profile")
    public OrganizerProfile updateProfile(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody ProfileUpdateRequest request) {
        return service.updateProfile(user, request);
    }

    @GetMapping("/dashboard")
    public DashboardSummary dashboard(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.buildDashboard(user, authHeader);
    }

    @GetMapping("/reports/events/{eventId}")
    public EventReport eventReport(
            @PathVariable Long eventId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.buildEventReport(eventId, authHeader);
    }

    @GetMapping(value = "/reports/events/{eventId}/csv", produces = "text/csv")
    public ResponseEntity<String> exportCsv(
            @PathVariable Long eventId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        String csv = service.exportEventReportCsv(eventId, authHeader);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=event-" + eventId + "-attendance-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
