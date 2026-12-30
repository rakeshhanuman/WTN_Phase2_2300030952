package com.eventpulse.ticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public final class TicketDtos {
    private TicketDtos() {}

    public record CreateBookingRequest(
            @NotNull Long eventId,
            @NotNull @Min(1) @Max(10) Integer quantity,
            String attendeeName
    ) {}

    public record ConfirmBookingRequest(String transactionRef) {}

    public record BookingResponse(
            Long id,
            String bookingReference,
            Long eventId,
            String eventTitle,
            String venue,
            String city,
            LocalDateTime eventStartTime,
            Long userId,
            String userName,
            String userEmail,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            String status,
            String paymentTransactionRef,
            Instant createdAt,
            List<TicketResponse> tickets
    ) {}

    public record TicketResponse(
            Long id,
            String ticketCode,
            String bookingReference,
            Long eventId,
            String eventTitle,
            Long organizerId,
            String venue,
            String city,
            LocalDateTime eventStartTime,
            Long attendeeId,
            String attendeeName,
            String attendeeEmail,
            BigDecimal pricePaid,
            String status,
            String qrCodeBase64,
            String qrPayload,
            Instant issuedAt,
            Instant checkedInAt
    ) {}

    public record EventTicketStats(
            Long eventId,
            int totalTickets,
            int confirmedTickets,
            int checkedInTickets,
            BigDecimal totalRevenue
    ) {}
}
