package com.eventpulse.event.config;

import com.eventpulse.event.entity.EventCategory;
import com.eventpulse.event.entity.EventEntity;
import com.eventpulse.event.entity.EventStatus;
import com.eventpulse.event.repository.EventCategoryRepository;
import com.eventpulse.event.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedCatalog(EventCategoryRepository categoryRepo, EventRepository eventRepo) {
        return args -> {
            EventCategory techConf = ensureCategory(categoryRepo, "Technical Conference", "technical-conference", "Multi-track engineering, cloud, and architecture conferences.", "#2563eb");
            EventCategory aiSummit = ensureCategory(categoryRepo, "AI & Data Summit", "ai-data-summit", "Applied GenAI, ML engineering, and analytics talks.", "#7c3aed");
            EventCategory hackathon = ensureCategory(categoryRepo, "Hackathon", "hackathon", "24-hour and 36-hour hands-on build competitions for students.", "#059669");
            EventCategory workshop = ensureCategory(categoryRepo, "Workshop", "workshop", "Guided coding labs and hands-on certification bootcamps.", "#d97706");
            EventCategory devops = ensureCategory(categoryRepo, "Cloud & DevOps", "cloud-devops", "Kubernetes, CI/CD, observability, and SRE sessions.", "#0891b2");

            if (eventRepo.count() > 0) return;

            seedEvent(eventRepo,
                    "India Cloud & AI Tech Conference 2027",
                    "Flagship 2-day technical conference featuring keynotes on Spring Boot microservices, distributed systems with Apache Kafka, GenAI engineering, live architecture reviews, and student career booths.",
                    techConf, 1L, "Priya Sharma", "organizer@eventpulse.io",
                    "HICC Convention Center, Hall A", "Hyderabad",
                    LocalDateTime.now().plusDays(14).withHour(9).withMinute(0),
                    LocalDateTime.now().plusDays(15).withHour(18).withMinute(0),
                    new BigDecimal("1499.00"), 300, 42,
                    "https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1200&q=80",
                    "Spring Boot,Kafka,Cloud,Microservices,Keynote");

            seedEvent(eventRepo,
                    "Applied GenAI & LLM Engineering Summit",
                    "Deep-dive sessions covering RAG architectures, agent evaluation, vector databases, and production deployment patterns for ML engineers and CS students.",
                    aiSummit, 1L, "Priya Sharma", "organizer@eventpulse.io",
                    "NIMHANS Convention Centre", "Bengaluru",
                    LocalDateTime.now().plusDays(21).withHour(9).withMinute(30),
                    LocalDateTime.now().plusDays(21).withHour(17).withMinute(30),
                    new BigDecimal("999.00"), 200, 68,
                    "https://images.unsplash.com/photo-1591115765373-5207764f72e7?auto=format&fit=crop&w=1200&q=80",
                    "AI,LLM,RAG,Python,Students");

            seedEvent(eventRepo,
                    "Smart Campus 36-Hour Hackathon",
                    "Form teams of up to 4 students and build scalable solutions for green mobility, campus fintech, and accessibility. Mentors, swag, and cash prizes included.",
                    hackathon, 1L, "Priya Sharma", "organizer@eventpulse.io",
                    "Anna University Innovation Hub", "Chennai",
                    LocalDateTime.now().plusDays(28).withHour(8).withMinute(0),
                    LocalDateTime.now().plusDays(29).withHour(20).withMinute(0),
                    new BigDecimal("299.00"), 160, 54,
                    "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1200&q=80",
                    "Hackathon,Coding,Prizes,Campus,React");

            seedEvent(eventRepo,
                    "Kubernetes & Kafka Zero-to-Prod Workshop",
                    "Full-day hands-on lab deploying Spring Boot microservices to Kubernetes with Apache Kafka event streaming, Prometheus dashboards, and canary rollouts.",
                    devops, 1L, "Priya Sharma", "organizer@eventpulse.io",
                    "Tower B Lab 4, Cyber Park", "Pune",
                    LocalDateTime.now().plusDays(10).withHour(10).withMinute(0),
                    LocalDateTime.now().plusDays(10).withHour(17).withMinute(0),
                    new BigDecimal("799.00"), 80, 29,
                    "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=1200&q=80",
                    "Kubernetes,Docker,Kafka,DevOps,Hands-on");

            seedEvent(eventRepo,
                    "Full-Stack React & Spring Security Lab",
                    "Learn JWT authentication, role-based access control, modern React state patterns, and REST API testing end-to-end in a mentored workshop.",
                    workshop, 1L, "Priya Sharma", "organizer@eventpulse.io",
                    "IIT Delhi Seminar Complex", "New Delhi",
                    LocalDateTime.now().plusDays(35).withHour(9).withMinute(30),
                    LocalDateTime.now().plusDays(35).withHour(16).withMinute(30),
                    new BigDecimal("0.00"), 120, 31,
                    "https://images.unsplash.com/photo-1523580494863-6f3031224c94?auto=format&fit=crop&w=1200&q=80",
                    "React,Spring Security,JWT,Free,Workshop");
        };
    }

    private EventCategory ensureCategory(EventCategoryRepository repo, String name, String slug, String desc, String color) {
        return repo.findBySlugIgnoreCase(slug).orElseGet(() -> {
            EventCategory c = new EventCategory();
            c.setName(name);
            c.setSlug(slug);
            c.setDescription(desc);
            c.setAccentColor(color);
            return repo.save(c);
        });
    }

    private void seedEvent(EventRepository repo, String title, String desc, EventCategory cat, Long orgId, String orgName, String orgEmail,
                           String venue, String city, LocalDateTime start, LocalDateTime end, BigDecimal price, int capacity, int booked,
                           String banner, String tags) {
        EventEntity e = new EventEntity();
        e.setTitle(title);
        e.setDescription(desc);
        e.setCategory(cat);
        e.setOrganizerId(orgId);
        e.setOrganizerName(orgName);
        e.setOrganizerEmail(orgEmail);
        e.setVenue(venue);
        e.setCity(city);
        e.setStartTime(start);
        e.setEndTime(end);
        e.setTicketPrice(price);
        e.setCapacity(capacity);
        e.setSeatsBooked(booked);
        e.setStatus(EventStatus.PUBLISHED);
        e.setBannerUrl(banner);
        e.setTags(tags);
        repo.save(e);
    }
}
