package com.eventpulse.organizer.kafka;

import com.eventpulse.common.kafka.EventMessages.*;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.organizer.entity.EventMetricSnapshot;
import com.eventpulse.organizer.repository.EventMetricSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OrganizerEventListener {
    private static final Logger log = LoggerFactory.getLogger(OrganizerEventListener.class);
    private final EventMetricSnapshotRepository snapshotRepo;

    public OrganizerEventListener(EventMetricSnapshotRepository snapshotRepo) {
        this.snapshotRepo = snapshotRepo;
    }

    @KafkaListener(topics = KafkaTopics.EVENT_CREATED, groupId = "organizer-service-group")
    public void onEventCreated(EventCreatedEvent event) {
        EventMetricSnapshot snap = snapshotRepo.findById(event.eventId()).orElseGet(EventMetricSnapshot::new);
        snap.setEventId(event.eventId());
        snap.setOrganizerId(event.organizerId());
        snap.setEventTitle(event.title());
        snap.setCapacity(event.capacity() != null ? event.capacity() : 0);
        snap.setLastSyncedAt(Instant.now());
        snapshotRepo.save(snap);
        log.info("OrganizerService synced created event {} ({})", event.eventId(), event.title());
    }

    @KafkaListener(topics = KafkaTopics.TICKET_ISSUED, groupId = "organizer-service-group")
    public void onTicketIssued(TicketIssuedEvent event) {
        EventMetricSnapshot snap = snapshotRepo.findById(event.eventId()).orElseGet(() -> {
            EventMetricSnapshot s = new EventMetricSnapshot();
            s.setEventId(event.eventId());
            s.setOrganizerId(event.organizerId() != null ? event.organizerId() : 1L);
            s.setEventTitle(event.eventTitle());
            return s;
        });
        snap.setTicketsSold(snap.getTicketsSold() + 1);
        BigDecimal price = event.pricePaid() != null ? event.pricePaid() : BigDecimal.ZERO;
        snap.setTotalRevenue(snap.getTotalRevenue().add(price));
        snap.setLastSyncedAt(Instant.now());
        snapshotRepo.save(snap);
        log.info("OrganizerService updated ticket sale metric for event {}", event.eventId());
    }

    @KafkaListener(topics = KafkaTopics.CHECKIN_COMPLETED, groupId = "organizer-service-group")
    public void onCheckInCompleted(CheckInCompletedEvent event) {
        EventMetricSnapshot snap = snapshotRepo.findById(event.eventId()).orElseGet(() -> {
            EventMetricSnapshot s = new EventMetricSnapshot();
            s.setEventId(event.eventId());
            s.setOrganizerId(event.organizerId() != null ? event.organizerId() : 1L);
            s.setEventTitle(event.eventTitle());
            return s;
        });
        snap.setCheckedInCount(snap.getCheckedInCount() + 1);
        snap.setLastSyncedAt(Instant.now());
        snapshotRepo.save(snap);
        log.info("OrganizerService updated check-in count for event {}", event.eventId());
    }
}
