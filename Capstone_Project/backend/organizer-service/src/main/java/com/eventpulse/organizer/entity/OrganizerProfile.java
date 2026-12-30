package com.eventpulse.organizer.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "organizer_profiles")
public class OrganizerProfile {
    @Id
    private Long userId;

    @Column(nullable = false, length = 160)
    private String organizationName;

    @Column(length = 120)
    private String contactName;

    @Column(nullable = false, length = 180)
    private String contactEmail;

    @Column(length = 200)
    private String website;

    @Column(length = 1000)
    private String bio;

    @Column(nullable = false)
    private boolean verified = true;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
