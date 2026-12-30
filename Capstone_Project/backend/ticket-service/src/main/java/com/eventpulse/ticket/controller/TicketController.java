package com.eventpulse.ticket.controller;

import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.ticket.dto.TicketDtos.*;
import com.eventpulse.ticket.service.TicketBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TicketController {
    private final TicketBookingService service;

    public TicketController(TicketBookingService service) {
        this.service = service;
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.createBooking(request, user, authHeader);
    }

    @GetMapping("/bookings/my")
    public List<BookingResponse> myBookings(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.myBookings(user.userId());
    }

    @PostMapping("/bookings/{bookingReference}/confirm")
    public BookingResponse confirmBooking(
            @PathVariable String bookingReference,
            @RequestBody(required = false) ConfirmBookingRequest request
    ) {
        String txn = request != null ? request.transactionRef() : null;
        return service.confirmBooking(bookingReference, txn);
    }

    @PostMapping("/bookings/{bookingReference}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable String bookingReference,
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.cancelBooking(bookingReference, user, authHeader);
    }

    @GetMapping("/tickets/my")
    public List<TicketResponse> myTickets(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.myTickets(user.userId());
    }

    @GetMapping("/tickets/{ticketCode}")
    public TicketResponse getTicket(@PathVariable String ticketCode) {
        return service.getTicketByCode(ticketCode);
    }

    @GetMapping(value = "/tickets/{ticketCode}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getTicketQr(@PathVariable String ticketCode) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(service.getTicketQrPng(ticketCode));
    }

    @PostMapping("/tickets/{ticketCode}/mark-checked-in")
    @PreAuthorize("hasAnyRole('STAFF','ORGANIZER','ADMIN')")
    public TicketResponse markCheckedIn(@PathVariable String ticketCode) {
        return service.markCheckedIn(ticketCode);
    }

    @GetMapping("/tickets/event/{eventId}")
    @PreAuthorize("hasAnyRole('ORGANIZER','STAFF','ADMIN')")
    public List<TicketResponse> listByEvent(@PathVariable Long eventId) {
        return service.listTicketsByEvent(eventId);
    }

    @GetMapping("/tickets/event/{eventId}/stats")
    @PreAuthorize("hasAnyRole('ORGANIZER','STAFF','ADMIN')")
    public EventTicketStats eventStats(@PathVariable Long eventId) {
        return service.getEventStats(eventId);
    }
}
