package com.eventpulse.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public final class PaymentDtos {
    private PaymentDtos() {}

    public record ProcessPaymentRequest(
            @NotNull Long bookingId,
            @NotBlank String bookingReference,
            @NotNull Long eventId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String paymentMethod,
            String paymentDetail,
            boolean simulateFailure
    ) {}

    public record PaymentResponse(
            Long id,
            String transactionRef,
            Long bookingId,
            String bookingReference,
            Long eventId,
            Long userId,
            String userEmail,
            BigDecimal amount,
            String currency,
            String paymentMethod,
            String status,
            String paymentDetailMasked,
            String failureReason,
            Instant createdAt,
            Map<String, Object> confirmedBooking
    ) {}
}
