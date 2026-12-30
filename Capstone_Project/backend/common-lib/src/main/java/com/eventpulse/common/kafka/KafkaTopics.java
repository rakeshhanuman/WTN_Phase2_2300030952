package com.eventpulse.common.kafka;

public final class KafkaTopics {
    public static final String USER_REGISTERED = "user.registered";
    public static final String EVENT_CREATED = "event.created";
    public static final String BOOKING_INITIATED = "booking.initiated";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String TICKET_ISSUED = "ticket.issued";
    public static final String CHECKIN_COMPLETED = "checkin.completed";

    private KafkaTopics() {}
}
