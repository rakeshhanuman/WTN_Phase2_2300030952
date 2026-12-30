package com.eventpulse.organizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.eventpulse.organizer", "com.eventpulse.common"})
public class OrganizerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrganizerServiceApplication.class, args);
    }
}
