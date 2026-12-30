package com.eventpulse.checkin.service;

import com.eventpulse.checkin.entity.CheckInRecord;
import com.eventpulse.checkin.repository.CheckInRepository;
import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.kafka.EventMessages.CheckInCompletedEvent;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.common.security.AuthenticatedUser;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class CheckInService {
    private static final Logger log = LoggerFactory.getLogger(CheckInService.class);

    public record ScanRequest(@NotBlank String codeOrPayload, String gate) {}
    public record CheckInStats(Long eventId, long totalCheckedIn) {}

    private final CheckInRepository repo;
    private final RestClient ticketClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public CheckInService(
            CheckInRepository repo,
            RestClient.Builder builder,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.services.ticket-url:http://localhost:8084}") String ticketUrl,
            @Value("${app.kafka.enabled:true}") boolean kafkaEnabled
    ) {
        this.repo = repo;
        this.ticketClient = builder.baseUrl(ticketUrl).build();
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public CheckInRecord scanAndCheckIn(ScanRequest req, AuthenticatedUser staff, String authHeader) {
        String ticketCode = extractTicketCode(req.codeOrPayload());
        if (repo.existsByTicketCode(ticketCode)) {
            CheckInRecord existing = repo.findByTicketCode(ticketCode).orElseThrow();
            throw new ApiException(HttpStatus.CONFLICT,
                    "Duplicate scan: " + existing.getAttendeeName() + " already checked in at " + existing.getGate());
        }

        Map<String, Object> ticket = fetchTicket(ticketCode, authHeader);
        String status = String.valueOf(ticket.get("status"));
        if ("CANCELLED".equals(status)) {
            throw new ApiException(HttpStatus.CONFLICT, "This ticket has been cancelled and is invalid for entry.");
        }
        if ("CHECKED_IN".equals(status)) {
            throw new ApiException(HttpStatus.CONFLICT, "This ticket has already been checked in.");
        }

        markTicketCheckedInSync(ticketCode, authHeader);

        String gate = req.gate() != null && !req.gate().isBlank() ? req.gate().trim() : "Main Gate A";
        CheckInRecord record = new CheckInRecord();
        record.setTicketCode(ticketCode);
        record.setEventId(toLong(ticket.get("eventId")));
        record.setEventTitle(String.valueOf(ticket.get("eventTitle")));
        record.setOrganizerId(toLong(ticket.get("organizerId")));
        record.setAttendeeId(toLong(ticket.get("attendeeId")));
        record.setAttendeeName(String.valueOf(ticket.get("attendeeName")));
        record.setAttendeeEmail(String.valueOf(ticket.get("attendeeEmail")));
        record.setCheckedInBy(staff.fullName());
        record.setGate(gate);
        record.setCheckedInAt(Instant.now());
        record = repo.save(record);

        publish(record);
        return record;
    }

    public List<CheckInRecord> listByEvent(Long eventId) {
        return repo.findByEventIdOrderByCheckedInAtDesc(eventId);
    }

    public List<CheckInRecord> recentCheckIns() {
        return repo.findTop30ByOrderByCheckedInAtDesc();
    }

    public CheckInStats getEventStats(Long eventId) {
        return new CheckInStats(eventId, repo.countByEventId(eventId));
    }

    private String extractTicketCode(String input) {
        String trimmed = input.trim();
        if (trimmed.startsWith("EVENTPULSE|")) {
            String[] parts = trimmed.split("\\|");
            if (parts.length >= 2) {
                return parts[1].trim();
            }
        }
        return trimmed;
    }

    private Map<String, Object> fetchTicket(String ticketCode, String authHeader) {
        try {
            Map<String, Object> ticket = ticketClient.get()
                    .uri("/api/tickets/" + ticketCode)
                    .header(HttpHeaders.AUTHORIZATION, authHeader != null ? authHeader : "")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (ticket == null) throw new ApiException(HttpStatus.NOT_FOUND, "Ticket not found: " + ticketCode);
            return ticket;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Invalid or unknown ticket code: " + ticketCode);
        }
    }

    private void markTicketCheckedInSync(String ticketCode, String authHeader) {
        try {
            ticketClient.post()
                    .uri("/api/tickets/" + ticketCode + "/mark-checked-in")
                    .header(HttpHeaders.AUTHORIZATION, authHeader != null ? authHeader : "")
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Sync mark-checked-in failed for {} (Kafka event will update): {}", ticketCode, ex.getMessage());
        }
    }

    private void publish(CheckInRecord r) {
        if (!kafkaEnabled) return;
        try {
            kafkaTemplate.send(KafkaTopics.CHECKIN_COMPLETED, r.getTicketCode(), new CheckInCompletedEvent(
                    r.getId(), r.getTicketCode(), r.getEventId(), r.getEventTitle(),
                    r.getOrganizerId(), r.getAttendeeId(), r.getAttendeeName(), r.getAttendeeEmail(),
                    r.getCheckedInBy(), r.getGate(), r.getCheckedInAt()
            ));
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing checkin.completed: {}", ex.getMessage());
        }
    }

    private long toLong(Object v) {
        if (v == null) return 0L;
        return v instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(v));
    }
}
