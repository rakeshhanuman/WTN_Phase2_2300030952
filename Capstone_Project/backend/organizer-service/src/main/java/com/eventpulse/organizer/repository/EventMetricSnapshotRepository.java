package com.eventpulse.organizer.repository;

import com.eventpulse.organizer.entity.EventMetricSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventMetricSnapshotRepository extends JpaRepository<EventMetricSnapshot, Long> {
    List<EventMetricSnapshot> findByOrganizerId(Long organizerId);
}
