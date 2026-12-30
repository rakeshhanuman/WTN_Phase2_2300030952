package com.eventpulse.organizer.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class OrganizerDtos {
    private OrganizerDtos() {}

    public record ProfileUpdateRequest(
            @NotBlank String organizationName,
            String website,
            String bio
    ) {}

    public record EventBreakdownRow(
            Long eventId,
            String title,
            String categoryName,
            String city,
            int capacity,
            int ticketsSold,
            int checkedInCount,
            BigDecimal revenue,
            double fillRatePercent,
            double attendanceRatePercent,
            String status
    ) {}

    public record DashboardSummary(
            int totalEvents,
            int totalTicketsSold,
            int totalCheckedIn,
            BigDecimal totalRevenue,
            double overallAttendanceRate,
            List<EventBreakdownRow> events
    ) {}

    public record EventReport(
            Long eventId,
            String title,
            String venue,
            String city,
            int capacity,
            int ticketsSold,
            int checkedInCount,
            BigDecimal totalRevenue,
            double attendanceRatePercent,
            List<Map<String, Object>> attendees
    ) {}
}
