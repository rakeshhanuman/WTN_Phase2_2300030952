package com.eventpulse.common.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public final class EventMessages {

    private EventMessages() {}

    public record UserRegisteredEvent(
            Long userId,
            String fullName,
            String email,
            String role,
            Instant occurredAt
    ) {}

    public record EventCreatedEvent(
            Long eventId,
            Long organizerId,
            String organizerEmail,
            String title,
            String categoryName,
            String venue,
            String city,
            LocalDateTime startTime,
            BigDecimal ticketPrice,
            Integer capacity,
            Instant occurredAt
    ) {}

    public record BookingInitiatedEvent(
            Long bookingId,
            String bookingReference,
            Long eventId,
            String eventTitle,
            Long userId,
            String userEmail,
            Integer quantity,
            BigDecimal totalAmount,
            Instant occurredAt
    ) {}

    public record PaymentProcessedEvent(
            Long paymentId,
            String transactionRef,
            Long bookingId,
            String bookingReference,
            Long eventId,
            Long userId,
            String userEmail,
            BigDecimal amount,
            String status,
            String paymentMethod,
            Instant occurredAt
    ) {}

    public record TicketIssuedEvent(
            Long ticketId,
            String ticketCode,
            String bookingReference,
            Long eventId,
            String eventTitle,
            Long organizerId,
            Long attendeeId,
            String attendeeName,
            String attendeeEmail,
            String venue,
            LocalDateTime eventStartTime,
            BigDecimal pricePaid,
            Instant occurredAt
    ) {}

    public record CheckInCompletedEvent(
            Long checkInId,
            String ticketCode,
            Long eventId,
            String eventTitle,
            Long organizerId,
            Long attendeeId,
            String attendeeName,
            String attendeeEmail,
            String checkedInBy,
            String gate,
            Instant checkedInAt
    ) {}
}
