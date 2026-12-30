package com.eventpulse.payment.controller;

import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.payment.dto.PaymentDtos.*;
import com.eventpulse.payment.service.PaymentProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentProcessingService service;

    public PaymentController(PaymentProcessingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse processPayment(
            @Valid @RequestBody ProcessPaymentRequest request,
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader
    ) {
        return service.processPayment(request, user, authHeader);
    }

    @GetMapping("/my")
    public List<PaymentResponse> myPayments(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.myPayments(user.userId());
    }

    @GetMapping("/{transactionRef}")
    public PaymentResponse getPayment(@PathVariable String transactionRef) {
        return service.getByTransactionRef(transactionRef);
    }
}
