package com.eventpulse.ticket.kafka;

import com.eventpulse.common.kafka.EventMessages.CheckInCompletedEvent;
import com.eventpulse.common.kafka.EventMessages.PaymentProcessedEvent;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.ticket.service.TicketBookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class TicketKafkaListener {
    private static final Logger log = LoggerFactory.getLogger(TicketKafkaListener.class);
    private final TicketBookingService bookingService;

    public TicketKafkaListener(TicketBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "ticket-service-group")
    public void onPaymentCompleted(PaymentProcessedEvent event) {
        log.info("Received payment.completed for booking {}", event.bookingReference());
        bookingService.confirmBooking(event.bookingReference(), event.transactionRef());
    }

    @KafkaListener(topics = KafkaTopics.CHECKIN_COMPLETED, groupId = "ticket-service-group")
    public void onCheckInCompleted(CheckInCompletedEvent event) {
        try {
            bookingService.markCheckedIn(event.ticketCode());
        } catch (Exception ex) {
            log.debug("Ticket {} already marked checked-in via sync path: {}", event.ticketCode(), ex.getMessage());
        }
    }
}
