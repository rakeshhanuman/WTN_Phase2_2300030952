package com.eventpulse.checkin.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "check_ins", uniqueConstraints = @UniqueConstraint(columnNames = "ticketCode"))
public class CheckInRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String ticketCode;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false, length = 180)
    private String eventTitle;

    @Column(nullable = false)
    private Long organizerId;

    @Column(nullable = false)
    private Long attendeeId;

    @Column(nullable = false, length = 120)
    private String attendeeName;

    @Column(nullable = false, length = 180)
    private String attendeeEmail;

    @Column(nullable = false, length = 120)
    private String checkedInBy;

    @Column(nullable = false, length = 60)
    private String gate;

    @Column(nullable = false, updatable = false)
    private Instant checkedInAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
    public Long getOrganizerId() { return organizerId; }
    public void setOrganizerId(Long organizerId) { this.organizerId = organizerId; }
    public Long getAttendeeId() { return attendeeId; }
    public void setAttendeeId(Long attendeeId) { this.attendeeId = attendeeId; }
    public String getAttendeeName() { return attendeeName; }
    public void setAttendeeName(String attendeeName) { this.attendeeName = attendeeName; }
    public String getAttendeeEmail() { return attendeeEmail; }
    public void setAttendeeEmail(String attendeeEmail) { this.attendeeEmail = attendeeEmail; }
    public String getCheckedInBy() { return checkedInBy; }
    public void setCheckedInBy(String checkedInBy) { this.checkedInBy = checkedInBy; }
    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }
    public Instant getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(Instant checkedInAt) { this.checkedInAt = checkedInAt; }
}
