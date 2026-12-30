package com.eventpulse.event.service;

import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.kafka.EventMessages.EventCreatedEvent;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.common.security.AuthenticatedUser;
import com.eventpulse.event.dto.EventDtos.*;
import com.eventpulse.event.entity.EventCategory;
import com.eventpulse.event.entity.EventEntity;
import com.eventpulse.event.entity.EventStatus;
import com.eventpulse.event.repository.EventCategoryRepository;
import com.eventpulse.event.repository.EventRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EventCatalogService {
    private static final Logger log = LoggerFactory.getLogger(EventCatalogService.class);

    private final EventRepository eventRepo;
    private final EventCategoryRepository categoryRepo;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public EventCatalogService(
            EventRepository eventRepo,
            EventCategoryRepository categoryRepo,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.enabled:true}") boolean kafkaEnabled
    ) {
        this.eventRepo = eventRepo;
        this.categoryRepo = categoryRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    public List<CategoryResponse> listCategories() {
        return categoryRepo.findAll(Sort.by("name")).stream().map(this::toCategoryResponse).toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest req) {
        String slug = toSlug(req.name());
        if (categoryRepo.existsBySlugIgnoreCase(slug)) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists: " + req.name());
        }
        EventCategory c = new EventCategory();
        c.setName(req.name().trim());
        c.setSlug(slug);
        c.setDescription(req.description());
        c.setAccentColor(req.accentColor() != null && !req.accentColor().isBlank() ? req.accentColor() : "#4f46e5");
        return toCategoryResponse(categoryRepo.save(c));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest req) {
        EventCategory c = categoryRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found."));
        c.setName(req.name().trim());
        c.setSlug(toSlug(req.name()));
        c.setDescription(req.description());
        if (req.accentColor() != null && !req.accentColor().isBlank()) {
            c.setAccentColor(req.accentColor());
        }
        return toCategoryResponse(categoryRepo.save(c));
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Category not found.");
        }
        categoryRepo.deleteById(id);
    }

    public List<EventResponse> searchEvents(
            String q,
            Long categoryId,
            String city,
            EventStatus status,
            BigDecimal maxPrice,
            LocalDate fromDate,
            LocalDate toDate,
            Long organizerId
    ) {
        Specification<EventEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("venue")), pattern),
                        cb.like(cb.lower(root.get("tags")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase(Locale.ROOT)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("ticketPrice"), maxPrice));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), fromDate.atStartOfDay()));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startTime"), toDate.atTime(23, 59, 59)));
            }
            if (organizerId != null) {
                predicates.add(cb.equal(root.get("organizerId"), organizerId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return eventRepo.findAll(spec, Sort.by(Sort.Direction.ASC, "startTime"))
                .stream().map(this::toEventResponse).toList();
    }

    public EventResponse getEvent(Long id) {
        return eventRepo.findById(id)
                .map(this::toEventResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found."));
    }

    public List<EventResponse> listByOrganizer(Long organizerId) {
        return eventRepo.findByOrganizerIdOrderByStartTimeAsc(organizerId)
                .stream().map(this::toEventResponse).toList();
    }

    @Transactional
    public EventResponse createEvent(EventRequest req, AuthenticatedUser user) {
        if (!req.endTime().isAfter(req.startTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Event end time must be after start time.");
        }
        EventCategory category = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Selected category does not exist."));

        EventEntity entity = new EventEntity();
        entity.setTitle(req.title().trim());
        entity.setDescription(req.description().trim());
        entity.setCategory(category);
        entity.setOrganizerId(user.userId());
        entity.setOrganizerName(user.fullName());
        entity.setOrganizerEmail(user.email());
        entity.setVenue(req.venue().trim());
        entity.setCity(req.city().trim());
        entity.setStartTime(req.startTime());
        entity.setEndTime(req.endTime());
        entity.setTicketPrice(req.ticketPrice());
        entity.setCapacity(req.capacity());
        entity.setSeatsBooked(0);
        entity.setStatus(req.status() != null ? req.status() : EventStatus.PUBLISHED);
        entity.setBannerUrl(req.bannerUrl());
        entity.setTags(req.tags());
        entity = eventRepo.save(entity);

        publishEventCreated(entity);
        return toEventResponse(entity);
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest req, AuthenticatedUser user) {
        EventEntity entity = eventRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found."));
        if (!user.hasAnyRole("ADMIN") && !entity.getOrganizerId().equals(user.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only edit events you created.");
        }
        if (req.capacity() < entity.getSeatsBooked()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Capacity cannot be less than seats already booked (" + entity.getSeatsBooked() + ").");
        }
        EventCategory category = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Selected category does not exist."));

        entity.setTitle(req.title().trim());
        entity.setDescription(req.description().trim());
        entity.setCategory(category);
        entity.setVenue(req.venue().trim());
        entity.setCity(req.city().trim());
        entity.setStartTime(req.startTime());
        entity.setEndTime(req.endTime());
        entity.setTicketPrice(req.ticketPrice());
        entity.setCapacity(req.capacity());
        if (req.status() != null) entity.setStatus(req.status());
        entity.setBannerUrl(req.bannerUrl());
        entity.setTags(req.tags());
        return toEventResponse(eventRepo.save(entity));
    }

    @Transactional
    public void deleteEvent(Long id, AuthenticatedUser user) {
        EventEntity entity = eventRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found."));
        if (!user.hasAnyRole("ADMIN") && !entity.getOrganizerId().equals(user.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only delete events you created.");
        }
        eventRepo.delete(entity);
    }

    @Transactional
    public EventResponse reserveSeats(Long id, int quantity) {
        EventEntity entity = eventRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found."));
        if (entity.getStatus() == EventStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "This event has been cancelled.");
        }
        if (entity.getSeatsAvailable() < quantity) {
            throw new ApiException(HttpStatus.CONFLICT, "Not enough seats available. Remaining: " + entity.getSeatsAvailable());
        }
        entity.setSeatsBooked(entity.getSeatsBooked() + quantity);
        if (entity.getSeatsAvailable() == 0) {
            entity.setStatus(EventStatus.SOLD_OUT);
        }
        return toEventResponse(eventRepo.save(entity));
    }

    @Transactional
    public EventResponse releaseSeats(Long id, int quantity) {
        EventEntity entity = eventRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found."));
        entity.setSeatsBooked(Math.max(0, entity.getSeatsBooked() - quantity));
        if (entity.getStatus() == EventStatus.SOLD_OUT && entity.getSeatsAvailable() > 0) {
            entity.setStatus(EventStatus.PUBLISHED);
        }
        return toEventResponse(eventRepo.save(entity));
    }

    private void publishEventCreated(EventEntity e) {
        if (!kafkaEnabled) return;
        try {
            EventCreatedEvent event = new EventCreatedEvent(
                    e.getId(), e.getOrganizerId(), e.getOrganizerEmail(), e.getTitle(),
                    e.getCategory().getName(), e.getVenue(), e.getCity(),
                    e.getStartTime(), e.getTicketPrice(), e.getCapacity(), Instant.now()
            );
            kafkaTemplate.send(KafkaTopics.EVENT_CREATED, e.getId().toString(), event);
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing event.created for {}: {}", e.getTitle(), ex.getMessage());
        }
    }

    private CategoryResponse toCategoryResponse(EventCategory c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getAccentColor());
    }

    private EventResponse toEventResponse(EventEntity e) {
        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(), toCategoryResponse(e.getCategory()),
                e.getOrganizerId(), e.getOrganizerName(), e.getOrganizerEmail(),
                e.getVenue(), e.getCity(), e.getStartTime(), e.getEndTime(),
                e.getTicketPrice(), e.getCapacity(), e.getSeatsBooked(), e.getSeatsAvailable(),
                e.getStatus(), e.getBannerUrl(), e.getTags(), e.getCreatedAt()
        );
    }

    private String toSlug(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
