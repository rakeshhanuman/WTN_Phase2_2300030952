package com.eventpulse.checkin.repository;

import com.eventpulse.checkin.entity.CheckInRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckInRecord, Long> {
    Optional<CheckInRecord> findByTicketCode(String ticketCode);
    boolean existsByTicketCode(String ticketCode);
    List<CheckInRecord> findByEventIdOrderByCheckedInAtDesc(Long eventId);
    List<CheckInRecord> findTop30ByOrderByCheckedInAtDesc();
    long countByEventId(Long eventId);
}
