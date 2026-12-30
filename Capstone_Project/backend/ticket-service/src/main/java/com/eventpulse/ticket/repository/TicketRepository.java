package com.eventpulse.ticket.repository;

import com.eventpulse.ticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketCode(String ticketCode);
    List<Ticket> findByBookingReference(String bookingReference);
    List<Ticket> findByAttendeeIdOrderByIssuedAtDesc(Long attendeeId);
    List<Ticket> findByEventIdOrderByIssuedAtDesc(Long eventId);
}
