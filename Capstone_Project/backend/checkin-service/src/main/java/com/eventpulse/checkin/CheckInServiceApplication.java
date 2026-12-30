package com.eventpulse.checkin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.eventpulse.checkin", "com.eventpulse.common"})
public class CheckInServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CheckInServiceApplication.class, args);
    }
}
