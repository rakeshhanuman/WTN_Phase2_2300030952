package com.eventpulse.event.repository;

import com.eventpulse.event.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventCategoryRepository extends JpaRepository<EventCategory, Long> {
    Optional<EventCategory> findBySlugIgnoreCase(String slug);
    boolean existsBySlugIgnoreCase(String slug);
}
