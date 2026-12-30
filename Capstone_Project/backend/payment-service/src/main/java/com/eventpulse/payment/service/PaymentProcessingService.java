package com.eventpulse.payment.service;

import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.kafka.EventMessages.PaymentProcessedEvent;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.payment.dto.PaymentDtos.*;
import com.eventpulse.payment.entity.Payment;
import com.eventpulse.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentProcessingService {
    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final PaymentRepository paymentRepo;
    private final RestClient ticketClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public PaymentProcessingService(
            PaymentRepository paymentRepo,
            RestClient.Builder builder,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.services.ticket-url:http://localhost:8084}") String ticketUrl,
            @Value("${app.kafka.enabled:true}") boolean kafkaEnabled
    ) {
        this.paymentRepo = paymentRepo;
        this.ticketClient = builder.baseUrl(ticketUrl).build();
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public PaymentResponse processPayment(ProcessPaymentRequest req, AuthenticatedUser user, String authHeader) {
        String txnRef = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        String method = req.paymentMethod().trim().toUpperCase();
        String masked = maskDetail(method, req.paymentDetail());

        Payment payment = new Payment();
        payment.setTransactionRef(txnRef);
        payment.setBookingId(req.bookingId());
        payment.setBookingReference(req.bookingReference());
        payment.setEventId(req.eventId());
        payment.setUserId(user.userId());
        payment.setUserEmail(user.email());
        payment.setAmount(req.amount());
        payment.setCurrency("INR");
        payment.setPaymentMethod(method);
        payment.setPaymentDetailMasked(masked);

        if (req.simulateFailure()) {
            payment.setStatus("FAILED");
            payment.setFailureReason("Declined by simulated payment gateway.");
            payment = paymentRepo.save(payment);
            publish(KafkaTopics.PAYMENT_FAILED, txnRef, new PaymentProcessedEvent(
                    payment.getId(), txnRef, payment.getBookingId(), payment.getBookingReference(),
                    payment.getEventId(), user.userId(), user.email(), payment.getAmount(), "FAILED", method, Instant.now()
            ));
            return toResponse(payment, null);
        }

        payment.setStatus("COMPLETED");
        payment = paymentRepo.save(payment);

        publish(KafkaTopics.PAYMENT_COMPLETED, txnRef, new PaymentProcessedEvent(
                payment.getId(), txnRef, payment.getBookingId(), payment.getBookingReference(),
                payment.getEventId(), user.userId(), user.email(), payment.getAmount(), "COMPLETED", method, Instant.now()
        ));

        Map<String, Object> confirmedBooking = confirmBookingSync(payment.getBookingReference(), txnRef, authHeader);
        return toResponse(payment, confirmedBooking);
    }

    public List<PaymentResponse> myPayments(Long userId) {
        return paymentRepo.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(p -> toResponse(p, null)).toList();
    }

    public PaymentResponse getByTransactionRef(String ref) {
        return paymentRepo.findByTransactionRef(ref)
                .map(p -> toResponse(p, null))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found: " + ref));
    }

    private Map<String, Object> confirmBookingSync(String bookingReference, String txnRef, String authHeader) {
        try {
            return ticketClient.post()
                    .uri("/api/bookings/" + bookingReference + "/confirm")
                    .header(HttpHeaders.AUTHORIZATION, authHeader != null ? authHeader : "")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("transactionRef", txnRef))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (Exception ex) {
            log.warn("Sync confirmation call to TicketService failed for {} (Kafka will retry): {}", bookingReference, ex.getMessage());
            return null;
        }
    }

    private String maskDetail(String method, String detail) {
        if (detail == null || detail.isBlank()) {
            return switch (method) {
                case "UPI" -> "student@upi";
                case "CARD" -> "•••• •••• •••• 4242";
                case "NET_BANKING" -> "State Bank NetBanking";
                default -> "EventPulse Wallet";
            };
        }
        String d = detail.trim();
        if ("CARD".equals(method) && d.replaceAll("\\s+", "").length() >= 4) {
            String digits = d.replaceAll("\\D", "");
            if (digits.length() >= 4) {
                return "•••• •••• •••• " + digits.substring(digits.length() - 4);
            }
        }
        return d;
    }

    private void publish(String topic, String key, Object payload) {
        if (!kafkaEnabled) return;
        try {
            kafkaTemplate.send(topic, key, payload);
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing to {}: {}", topic, ex.getMessage());
        }
    }

    private PaymentResponse toResponse(Payment p, Map<String, Object> confirmedBooking) {
        return new PaymentResponse(
                p.getId(), p.getTransactionRef(), p.getBookingId(), p.getBookingReference(),
                p.getEventId(), p.getUserId(), p.getUserEmail(), p.getAmount(), p.getCurrency(),
                p.getPaymentMethod(), p.getStatus(), p.getPaymentDetailMasked(), p.getFailureReason(),
                p.getCreatedAt(), confirmedBooking
        );
    }
}
