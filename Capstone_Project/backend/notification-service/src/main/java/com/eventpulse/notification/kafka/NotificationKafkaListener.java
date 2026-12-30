package com.eventpulse.notification.kafka;

import com.eventpulse.common.kafka.EventMessages.*;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.notification.entity.NotificationLog;
import com.eventpulse.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationKafkaListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaListener.class);
    private final NotificationRepository repo;

    public NotificationKafkaListener(NotificationRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = KafkaTopics.USER_REGISTERED, groupId = "notification-service-group")
    public void onUserRegistered(UserRegisteredEvent e) {
        save(e.email(), "EMAIL", KafkaTopics.USER_REGISTERED,
                "Welcome to EventPulse, " + e.fullName() + "!",
                "Your " + e.role() + " account is ready. Discover technical conferences, book tickets, and access QR entry passes.");
    }

    @KafkaListener(topics = KafkaTopics.EVENT_CREATED, groupId = "notification-service-group")
    public void onEventCreated(EventCreatedEvent e) {
        save(e.organizerEmail(), "IN_APP", KafkaTopics.EVENT_CREATED,
                "Event Published: " + e.title(),
                "Your event in " + e.city() + " (" + e.venue() + ") is live with " + e.capacity() + " seats.");
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "notification-service-group")
    public void onPaymentCompleted(PaymentProcessedEvent e) {
        save(e.userEmail(), "EMAIL", KafkaTopics.PAYMENT_COMPLETED,
                "Payment Receipt: " + e.transactionRef(),
                "Payment of INR " + e.amount() + " via " + e.paymentMethod() + " succeeded for booking " + e.bookingReference() + ".");
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "notification-service-group")
    public void onPaymentFailed(PaymentProcessedEvent e) {
        save(e.userEmail(), "EMAIL", KafkaTopics.PAYMENT_FAILED,
                "Payment Failed for " + e.bookingReference(),
                "Your payment attempt of INR " + e.amount() + " could not be processed. Please retry checkout.");
    }

    @KafkaListener(topics = KafkaTopics.TICKET_ISSUED, groupId = "notification-service-group")
    public void onTicketIssued(TicketIssuedEvent e) {
        save(e.attendeeEmail(), "EMAIL", KafkaTopics.TICKET_ISSUED,
                "Your QR Entry Pass: " + e.eventTitle(),
                "Ticket " + e.ticketCode() + " is confirmed for " + e.venue() + ". Show the QR code in My Tickets at the gate.");
    }

    @KafkaListener(topics = KafkaTopics.CHECKIN_COMPLETED, groupId = "notification-service-group")
    public void onCheckInCompleted(CheckInCompletedEvent e) {
        save(e.attendeeEmail(), "IN_APP", KafkaTopics.CHECKIN_COMPLETED,
                "Checked In: " + e.eventTitle(),
                "Pass " + e.ticketCode() + " was verified at " + e.gate() + " by " + e.checkedInBy() + ". Enjoy the event!");
    }

    private void save(String email, String channel, String topic, String subject, String message) {
        NotificationLog n = new NotificationLog();
        n.setRecipientEmail(email);
        n.setChannel(channel);
        n.setEventTopic(topic);
        n.setSubject(subject);
        n.setMessage(message);
        repo.save(n);
        log.info("[NOTIFICATION -> {}] ({}) {}", email, topic, subject);
    }
}
