package com.eventpulse.ticket.service;

import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.kafka.EventMessages.*;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.ticket.dto.TicketDtos.*;
import com.eventpulse.ticket.entity.Booking;
import com.eventpulse.ticket.entity.Ticket;
import com.eventpulse.ticket.repository.BookingRepository;
import com.eventpulse.ticket.repository.TicketRepository;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class TicketBookingService {
    private static final Logger log = LoggerFactory.getLogger(TicketBookingService.class);

    private final BookingRepository bookingRepo;
    private final TicketRepository ticketRepo;
    private final QrCodeService qrCodeService;
    private final RestClient eventClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public TicketBookingService(
            BookingRepository bookingRepo,
            TicketRepository ticketRepo,
            QrCodeService qrCodeService,
            RestClient.Builder builder,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.services.event-url:http://localhost:8082}") String eventUrl,
            @Value("${app.kafka.enabled:true}") boolean kafkaEnabled
    ) {
        this.bookingRepo = bookingRepo;
        this.ticketRepo = ticketRepo;
        this.qrCodeService = qrCodeService;
        this.eventClient = builder.baseUrl(eventUrl).build();
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest req, AuthenticatedUser user, String authHeader) {
        Map<String, Object> eventData = fetchAndReserveEvent(req.eventId(), req.quantity(), authHeader);

        String title = String.valueOf(eventData.get("title"));
        String venue = String.valueOf(eventData.get("venue"));
        String city = String.valueOf(eventData.get("city"));
        Long organizerId = toLong(eventData.get("organizerId"));
        BigDecimal unitPrice = toBigDecimal(eventData.get("ticketPrice"));
        LocalDateTime startTime = LocalDateTime.parse(String.valueOf(eventData.get("startTime")));

        String ref = "BKG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(req.quantity()));

        Booking booking = new Booking();
        booking.setBookingReference(ref);
        booking.setEventId(req.eventId());
        booking.setEventTitle(title);
        booking.setOrganizerId(organizerId);
        booking.setVenue(venue);
        booking.setCity(city);
        booking.setEventStartTime(startTime);
        booking.setUserId(user.userId());
        booking.setUserName(req.attendeeName() != null && !req.attendeeName().isBlank() ? req.attendeeName().trim() : user.fullName());
        booking.setUserEmail(user.email());
        booking.setQuantity(req.quantity());
        booking.setUnitPrice(unitPrice);
        booking.setTotalAmount(total);
        booking.setStatus(total.compareTo(BigDecimal.ZERO) == 0 ? "CONFIRMED" : "PENDING_PAYMENT");
        booking = bookingRepo.save(booking);

        publish(KafkaTopics.BOOKING_INITIATED, ref, new BookingInitiatedEvent(
                booking.getId(), ref, booking.getEventId(), title, user.userId(), user.email(), req.quantity(), total, Instant.now()
        ));

        List<TicketResponse> issuedTickets = List.of();
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            issuedTickets = issueTicketsForBooking(booking);
        }
        return toBookingResponse(booking, issuedTickets);
    }

    @Transactional
    public BookingResponse confirmBooking(String bookingReference, String transactionRef) {
        Booking booking = bookingRepo.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found: " + bookingReference));
        if ("CONFIRMED".equals(booking.getStatus())) {
            List<TicketResponse> existing = ticketRepo.findByBookingReference(bookingReference).stream().map(this::toTicketResponse).toList();
            return toBookingResponse(booking, existing);
        }
        booking.setStatus("CONFIRMED");
        booking.setPaymentTransactionRef(transactionRef);
        bookingRepo.save(booking);

        List<TicketResponse> issued = issueTicketsForBooking(booking);
        return toBookingResponse(booking, issued);
    }

    @Transactional
    public BookingResponse cancelBooking(String bookingReference, AuthenticatedUser user, String authHeader) {
        Booking booking = bookingRepo.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (!user.hasAnyRole("ADMIN", "ORGANIZER") && !booking.getUserId().equals(user.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own bookings.");
        }
        if ("CANCELLED".equals(booking.getStatus())) {
            return toBookingResponse(booking, List.of());
        }
        booking.setStatus("CANCELLED");
        bookingRepo.save(booking);

        ticketRepo.findByBookingReference(bookingReference).forEach(t -> {
            t.setStatus("CANCELLED");
            ticketRepo.save(t);
        });
        releaseEventSeats(booking.getEventId(), booking.getQuantity(), authHeader);
        return toBookingResponse(booking, List.of());
    }

    private List<TicketResponse> issueTicketsForBooking(Booking booking) {
        List<TicketResponse> result = new ArrayList<>();
        for (int i = 1; i <= booking.getQuantity(); i++) {
            String code = "EVT-" + booking.getEventId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String qrPayload = String.format("EVENTPULSE|%s|%d|%s|%s",
                    code, booking.getEventId(), booking.getBookingReference(), booking.getUserEmail());
            String qrBase64 = qrCodeService.generateBase64DataUrl(qrPayload);

            Ticket ticket = new Ticket();
            ticket.setTicketCode(code);
            ticket.setBookingReference(booking.getBookingReference());
            ticket.setEventId(booking.getEventId());
            ticket.setEventTitle(booking.getEventTitle());
            ticket.setOrganizerId(booking.getOrganizerId());
            ticket.setVenue(booking.getVenue());
            ticket.setCity(booking.getCity());
            ticket.setEventStartTime(booking.getEventStartTime());
            ticket.setAttendeeId(booking.getUserId());
            ticket.setAttendeeName(booking.getUserName());
            ticket.setAttendeeEmail(booking.getUserEmail());
            ticket.setPricePaid(booking.getUnitPrice());
            ticket.setStatus("VALID");
            ticket.setQrPayload(qrPayload);
            ticket.setQrCodeBase64(qrBase64);
            ticket = ticketRepo.save(ticket);

            publish(KafkaTopics.TICKET_ISSUED, code, new TicketIssuedEvent(
                    ticket.getId(), code, booking.getBookingReference(), booking.getEventId(),
                    booking.getEventTitle(), booking.getOrganizerId(), booking.getUserId(),
                    booking.getUserName(), booking.getUserEmail(), booking.getVenue(),
                    booking.getEventStartTime(), booking.getUnitPrice(), Instant.now()
            ));
            result.add(toTicketResponse(ticket));
        }
        return result;
    }

    public List<BookingResponse> myBookings(Long userId) {
        return bookingRepo.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(b -> toBookingResponse(b, ticketRepo.findByBookingReference(b.getBookingReference()).stream().map(this::toTicketResponse).toList()))
                .toList();
    }

    public List<TicketResponse> myTickets(Long userId) {
        return ticketRepo.findByAttendeeIdOrderByIssuedAtDesc(userId).stream().map(this::toTicketResponse).toList();
    }

    public TicketResponse getTicketByCode(String ticketCode) {
        return ticketRepo.findByTicketCode(ticketCode.trim())
                .map(this::toTicketResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found: " + ticketCode));
    }

    public byte[] getTicketQrPng(String ticketCode) {
        Ticket ticket = ticketRepo.findByTicketCode(ticketCode.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found: " + ticketCode));
        return qrCodeService.generatePngBytes(ticket.getQrPayload(), 360, 360);
    }

    public List<TicketResponse> listTicketsByEvent(Long eventId) {
        return ticketRepo.findByEventIdOrderByIssuedAtDesc(eventId).stream().map(this::toTicketResponse).toList();
    }

    public EventTicketStats getEventStats(Long eventId) {
        List<Ticket> tickets = ticketRepo.findByEventIdOrderByIssuedAtDesc(eventId);
        int confirmed = 0;
        int checkedIn = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (Ticket t : tickets) {
            if (!"CANCELLED".equals(t.getStatus())) {
                confirmed++;
                revenue = revenue.add(t.getPricePaid() != null ? t.getPricePaid() : BigDecimal.ZERO);
            }
            if ("CHECKED_IN".equals(t.getStatus())) {
                checkedIn++;
            }
        }
        return new EventTicketStats(eventId, tickets.size(), confirmed, checkedIn, revenue);
    }

    @Transactional
    public TicketResponse markCheckedIn(String ticketCode) {
        Ticket ticket = ticketRepo.findByTicketCode(ticketCode.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found: " + ticketCode));
        if ("CANCELLED".equals(ticket.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot check in a cancelled ticket.");
        }
        if ("CHECKED_IN".equals(ticket.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ticket already checked in at " + ticket.getCheckedInAt());
        }
        ticket.setStatus("CHECKED_IN");
        ticket.setCheckedInAt(Instant.now());
        return toTicketResponse(ticketRepo.save(ticket));
    }

    private Map<String, Object> fetchAndReserveEvent(Long eventId, int quantity, String authHeader) {
        try {
            Map<String, Object> event = eventClient.post()
                    .uri("/api/events/" + eventId + "/reserve")
                    .header(HttpHeaders.AUTHORIZATION, authHeader != null ? authHeader : "")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("quantity", quantity))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (event == null) throw new ApiException(HttpStatus.BAD_GATEWAY, "EventService returned empty response.");
            return event;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.CONFLICT, "Unable to reserve seats for event #" + eventId + ": " + ex.getMessage());
        }
    }

    private void releaseEventSeats(Long eventId, int quantity, String authHeader) {
        try {
            eventClient.post()
                    .uri("/api/events/" + eventId + "/release")
                    .header(HttpHeaders.AUTHORIZATION, authHeader != null ? authHeader : "")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("quantity", quantity))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Failed to release {} seats for event {}: {}", quantity, eventId, ex.getMessage());
        }
    }

    private void publish(String topic, String key, Object payload) {
        if (!kafkaEnabled) return;
        try {
            kafkaTemplate.send(topic, key, payload);
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing to {}: {}", topic, ex.getMessage());
        }
    }

    private BookingResponse toBookingResponse(Booking b, List<TicketResponse> tickets) {
        return new BookingResponse(
                b.getId(), b.getBookingReference(), b.getEventId(), b.getEventTitle(),
                b.getVenue(), b.getCity(), b.getEventStartTime(), b.getUserId(), b.getUserName(),
                b.getUserEmail(), b.getQuantity(), b.getUnitPrice(), b.getTotalAmount(),
                b.getStatus(), b.getPaymentTransactionRef(), b.getCreatedAt(), tickets
        );
    }

    private TicketResponse toTicketResponse(Ticket t) {
        return new TicketResponse(
                t.getId(), t.getTicketCode(), t.getBookingReference(), t.getEventId(), t.getEventTitle(),
                t.getOrganizerId(), t.getVenue(), t.getCity(), t.getEventStartTime(),
                t.getAttendeeId(), t.getAttendeeName(), t.getAttendeeEmail(), t.getPricePaid(),
                t.getStatus(), t.getQrCodeBase64(), t.getQrPayload(), t.getIssuedAt(), t.getCheckedInAt()
        );
    }

    private long toLong(Object v) {
        return v instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(v));
    }

    private BigDecimal toBigDecimal(Object v) {
        return v instanceof BigDecimal bd ? bd : new BigDecimal(String.valueOf(v));
    }
}
