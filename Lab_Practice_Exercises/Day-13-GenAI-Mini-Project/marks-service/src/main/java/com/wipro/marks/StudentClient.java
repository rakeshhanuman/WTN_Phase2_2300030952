package com.wipro.marks;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "student-service")
public interface StudentClient {
    @GetMapping("/api/students/{id}")
    StudentDto getStudent(@PathVariable("id") Integer id);
}
