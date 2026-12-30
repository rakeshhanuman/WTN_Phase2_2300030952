package com.eventpulse.organizer.service;

import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.organizer.dto.OrganizerDtos.*;
import com.eventpulse.organizer.entity.EventMetricSnapshot;
import com.eventpulse.organizer.entity.OrganizerProfile;
import com.eventpulse.organizer.repository.EventMetricSnapshotRepository;
import com.eventpulse.organizer.repository.OrganizerProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class OrganizerReportService {
    private static final Logger log = LoggerFactory.getLogger(OrganizerReportService.class);

    private final OrganizerProfileRepository profileRepo;
    private final EventMetricSnapshotRepository snapshotRepo;
    private final RestClient eventClient;
    private final RestClient ticketClient;
    private final RestClient checkInClient;

    public OrganizerReportService(
            OrganizerProfileRepository profileRepo,
            EventMetricSnapshotRepository snapshotRepo,
            RestClient.Builder builder,
            @Value("${app.services.event-url:http://localhost:8082}") String eventUrl,
            @Value("${app.services.ticket-url:http://localhost:8084}") String ticketUrl,
            @Value("${app.services.checkin-url:http://localhost:8086}") String checkInUrl
    ) {
        this.profileRepo = profileRepo;
        this.snapshotRepo = snapshotRepo;
        this.eventClient = builder.baseUrl(eventUrl).build();
        this.ticketClient = builder.baseUrl(ticketUrl).build();
        this.checkInClient = builder.baseUrl(checkInUrl).build();
    }

    public OrganizerProfile getOrInitProfile(AuthenticatedUser user) {
        return profileRepo.findById(user.userId()).orElseGet(() -> {
            OrganizerProfile p = new OrganizerProfile();
            p.setUserId(user.userId());
            p.setOrganizationName(user.fullName() + " Events");
            p.setContactName(user.fullName());
            p.setContactEmail(user.email());
            p.setBio("Verified organizer hosting technical conferences, workshops, and student hackathons.");
            return profileRepo.save(p);
        });
    }

    public OrganizerProfile updateProfile(AuthenticatedUser user, ProfileUpdateRequest req) {
        OrganizerProfile p = getOrInitProfile(user);
        p.setOrganizationName(req.organizationName().trim());
        p.setWebsite(req.website());
        p.setBio(req.bio());
        p.setUpdatedAt(Instant.now());
        return profileRepo.save(p);
    }

    @SuppressWarnings("unchecked")
    public DashboardSummary buildDashboard(AuthenticatedUser user, String bearerToken) {
        List<Map<String, Object>> events = fetchEvents(user, bearerToken);
        List<EventBreakdownRow> rows = new ArrayList<>();
        int totalTickets = 0;
        int totalCheckedIn = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Map<String, Object> ev : events) {
            Long eventId = toLong(ev.get("id"));
            String title = String.valueOf(ev.getOrDefault("title", "Event"));
            String city = String.valueOf(ev.getOrDefault("city", ""));
            String status = String.valueOf(ev.getOrDefault("status", "PUBLISHED"));
            int capacity = toInt(ev.get("capacity"));
            int seatsBooked = toInt(ev.get("seatsBooked"));
            BigDecimal price = toBigDecimal(ev.get("ticketPrice"));
            String categoryName = "";
            if (ev.get("category") instanceof Map<?, ?> cat) {
                categoryName = String.valueOf(cat.get("name"));
            }

            Map<String, Object> ticketStats = safeGetMap(ticketClient, "/api/tickets/event/" + eventId + "/stats", bearerToken);
            Map<String, Object> checkInStats = safeGetMap(checkInClient, "/api/checkins/event/" + eventId + "/stats", bearerToken);

            EventMetricSnapshot snap = snapshotRepo.findById(eventId).orElse(null);

            int sold = ticketStats != null ? toInt(ticketStats.get("confirmedTickets")) : (snap != null ? snap.getTicketsSold() : seatsBooked);
            int displaySold = Math.max(sold, seatsBooked);
            int checkedIn = checkInStats != null ? toInt(checkInStats.get("totalCheckedIn")) : (snap != null ? snap.getCheckedInCount() : 0);
            BigDecimal revenue = ticketStats != null && ticketStats.containsKey("totalRevenue")
                    ? toBigDecimal(ticketStats.get("totalRevenue"))
                    : price.multiply(BigDecimal.valueOf(displaySold));

            double fillRate = capacity > 0 ? round1((displaySold * 100.0) / capacity) : 0.0;
            double attendanceRate = displaySold > 0 ? round1((checkedIn * 100.0) / displaySold) : 0.0;

            totalTickets += displaySold;
            totalCheckedIn += checkedIn;
            totalRevenue = totalRevenue.add(revenue);

            rows.add(new EventBreakdownRow(eventId, title, categoryName, city, capacity, displaySold, checkedIn, revenue, fillRate, attendanceRate, status));
        }

        double overallAttendance = totalTickets > 0 ? round1((totalCheckedIn * 100.0) / totalTickets) : 0.0;
        return new DashboardSummary(rows.size(), totalTickets, totalCheckedIn, totalRevenue, overallAttendance, rows);
    }

    public EventReport buildEventReport(Long eventId, String bearerToken) {
        Map<String, Object> ev = safeGetMap(eventClient, "/api/events/" + eventId, bearerToken);
        List<Map<String, Object>> tickets = safeGetList(ticketClient, "/api/tickets/event/" + eventId, bearerToken);
        Map<String, Object> checkInStats = safeGetMap(checkInClient, "/api/checkins/event/" + eventId + "/stats", bearerToken);

        String title = ev != null ? String.valueOf(ev.getOrDefault("title", "Event #" + eventId)) : "Event #" + eventId;
        String venue = ev != null ? String.valueOf(ev.getOrDefault("venue", "")) : "";
        String city = ev != null ? String.valueOf(ev.getOrDefault("city", "")) : "";
        int capacity = ev != null ? toInt(ev.get("capacity")) : 0;

        int sold = tickets.size();
        int checkedIn = checkInStats != null ? toInt(checkInStats.get("totalCheckedIn"))
                : (int) tickets.stream().filter(t -> "CHECKED_IN".equals(String.valueOf(t.get("status")))).count();
        BigDecimal revenue = tickets.stream()
                .filter(t -> !"CANCELLED".equals(String.valueOf(t.get("status"))))
                .map(t -> toBigDecimal(t.get("pricePaid")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double attendanceRate = sold > 0 ? round1((checkedIn * 100.0) / sold) : 0.0;
        return new EventReport(eventId, title, venue, city, capacity, sold, checkedIn, revenue, attendanceRate, tickets);
    }

    public String exportEventReportCsv(Long eventId, String bearerToken) {
        EventReport report = buildEventReport(eventId, bearerToken);
        StringBuilder sb = new StringBuilder();
        sb.append("TicketCode,BookingReference,AttendeeName,AttendeeEmail,Status,PricePaid,IssuedAt,CheckedInAt\n");
        for (Map<String, Object> row : report.attendees()) {
            sb.append(csv(row.get("ticketCode"))).append(',')
              .append(csv(row.get("bookingReference"))).append(',')
              .append(csv(row.get("attendeeName"))).append(',')
              .append(csv(row.get("attendeeEmail"))).append(',')
              .append(csv(row.get("status"))).append(',')
              .append(csv(row.get("pricePaid"))).append(',')
              .append(csv(row.get("issuedAt"))).append(',')
              .append(csv(row.get("checkedInAt"))).append('\n');
        }
        return sb.toString();
    }

    private List<Map<String, Object>> fetchEvents(AuthenticatedUser user, String bearerToken) {
        String path = user.hasAnyRole("ADMIN") ? "/api/events" : "/api/events/my";
        return safeGetList(eventClient, path, bearerToken);
    }

    private Map<String, Object> safeGetMap(RestClient client, String uri, String token) {
        try {
            return client.get()
                    .uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, token != null ? token : "")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (Exception ex) {
            log.debug("Could not call {}: {}", uri, ex.getMessage());
            return null;
        }
    }

    private List<Map<String, Object>> safeGetList(RestClient client, String uri, String token) {
        try {
            List<Map<String, Object>> result = client.get()
                    .uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, token != null ? token : "")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return result != null ? result : List.of();
        } catch (Exception ex) {
            log.debug("Could not call {}: {}", uri, ex.getMessage());
            return List.of();
        }
    }

    private String csv(Object v) {
        String s = v == null ? "" : String.valueOf(v);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private long toLong(Object v) {
        return v instanceof Number n ? n.longValue() : Long.parseLong(String.valueOf(v));
    }

    private int toInt(Object v) {
        if (v == null) return 0;
        return v instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(v));
    }

    private BigDecimal toBigDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        return v instanceof BigDecimal bd ? bd : new BigDecimal(String.valueOf(v));
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
