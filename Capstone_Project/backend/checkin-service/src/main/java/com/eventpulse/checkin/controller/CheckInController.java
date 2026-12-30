package com.eventpulse.checkin.controller;

import com.eventpulse.checkin.entity.CheckInRecord;
import com.eventpulse.checkin.service.CheckInService;
import com.eventpulse.checkin.service.CheckInService.CheckInStats;
import com.eventpulse.checkin.service.CheckInService.ScanRequest;
import com.eventpulse.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checkins")
@PreAuthorize("hasAnyRole('STAFF','ORGANIZER','ADMIN')")
public class CheckInController {
    private final CheckInService service;

    public CheckInController(CheckInService service) {
        this.service = service;
    }

    @PostMapping("/scan")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInRecord scan(
            @Valid @RequestBody ScanRequest request,
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.scanAndCheckIn(request, user, authHeader);
    }

    @GetMapping("/event/{eventId}")
    public List<CheckInRecord> listByEvent(@PathVariable Long eventId) {
        return service.listByEvent(eventId);
    }

    @GetMapping("/event/{eventId}/stats")
    public CheckInStats eventStats(@PathVariable Long eventId) {
        return service.getEventStats(eventId);
    }

    @GetMapping("/recent")
    public List<CheckInRecord> recent() {
        return service.recentCheckIns();
    }
}
