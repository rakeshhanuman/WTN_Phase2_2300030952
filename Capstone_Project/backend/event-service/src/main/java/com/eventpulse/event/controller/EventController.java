package com.eventpulse.event.controller;

import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.event.dto.EventDtos.*;
import com.eventpulse.event.entity.EventStatus;
import com.eventpulse.event.service.EventCatalogService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EventController {
    private final EventCatalogService service;

    public EventController(EventCatalogService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> listCategories() {
        return service.listCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return service.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return service.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public void deleteCategory(@PathVariable Long id) {
        service.deleteCategory(id);
    }

    @GetMapping("/events")
    public List<EventResponse> searchEvents(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Long organizerId
    ) {
        return service.searchEvents(q, categoryId, city, status, maxPrice, fromDate, toDate, organizerId);
    }

    @GetMapping("/events/my")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public List<EventResponse> myEvents(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.listByOrganizer(user.userId());
    }

    @GetMapping("/events/{id}")
    public EventResponse getEvent(@PathVariable Long id) {
        return service.getEvent(id);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public EventResponse createEvent(@Valid @RequestBody EventRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        return service.createEvent(request, user);
    }

    @PutMapping("/events/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public EventResponse updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        return service.updateEvent(id, request, user);
    }

    @DeleteMapping("/events/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    public void deleteEvent(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        service.deleteEvent(id, user);
    }

    @PostMapping("/events/{id}/reserve")
    public EventResponse reserveSeats(@PathVariable Long id, @Valid @RequestBody SeatChangeRequest request) {
        return service.reserveSeats(id, request.quantity());
    }

    @PostMapping("/events/{id}/release")
    public EventResponse releaseSeats(@PathVariable Long id, @Valid @RequestBody SeatChangeRequest request) {
        return service.releaseSeats(id, request.quantity());
    }
}
