package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@RestController
@RequestMapping("/api/students")
public class StudentCourseController {
    private final StudentService students;
    private final CourseClient courses;

    public StudentCourseController(StudentService students, CourseClient courses) {
        this.students = students; this.courses = courses;
    }

    @GetMapping("/{id}/course")
    @CircuitBreaker(name = "courseService", fallbackMethod = "courseFallback")
    public CourseDto course(@PathVariable Integer id) {
        return courses.getCourse(students.findById(id).getCourseId());
    }

    // Called when course-service fails or the circuit is OPEN
    public CourseDto courseFallback(Integer id, feign.FeignException e) {
        return new CourseDto(0, "Course service unavailable", "-", 0);
    }

    public CourseDto courseFallback(Integer id, io.github.resilience4j.circuitbreaker.CallNotPermittedException e) {
        return new CourseDto(0, "Course service unavailable (circuit open)", "-", 0);
    }
}
