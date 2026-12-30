package com.eventpulse.event.dto;

import com.eventpulse.event.entity.EventStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public final class EventDtos {
    private EventDtos() {}

    public record CategoryRequest(
            @NotBlank @Size(max = 80) String name,
            String description,
            String accentColor
    ) {}

    public record CategoryResponse(
            Long id,
            String name,
            String slug,
            String description,
            String accentColor
    ) {}

    public record EventRequest(
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 2500) String description,
            @NotNull Long categoryId,
            @NotBlank String venue,
            @NotBlank String city,
            @NotNull LocalDateTime startTime,
            @NotNull LocalDateTime endTime,
            @NotNull @DecimalMin("0.00") BigDecimal ticketPrice,
            @NotNull @Min(1) Integer capacity,
            EventStatus status,
            String bannerUrl,
            String tags
    ) {}

    public record EventResponse(
            Long id,
            String title,
            String description,
            CategoryResponse category,
            Long organizerId,
            String organizerName,
            String organizerEmail,
            String venue,
            String city,
            LocalDateTime startTime,
            LocalDateTime endTime,
            BigDecimal ticketPrice,
            Integer capacity,
            Integer seatsBooked,
            Integer seatsAvailable,
            EventStatus status,
            String bannerUrl,
            String tags,
            Instant createdAt
    ) {}

    public record SeatChangeRequest(@NotNull @Min(1) Integer quantity) {}
}
