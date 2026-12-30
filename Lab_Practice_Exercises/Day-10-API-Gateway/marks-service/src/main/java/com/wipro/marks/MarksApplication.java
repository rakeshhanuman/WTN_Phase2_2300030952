package com.wipro.marks;

import java.util.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MarksApplication {
    public static void main(String[] args) { SpringApplication.run(MarksApplication.class, args); }
}
