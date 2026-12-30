package com.wipro.mono.course;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import com.wipro.mono.department.DepartmentRepository;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private final CourseRepository repo;
    private final DepartmentRepository departments;

    public CourseController(CourseRepository repo, DepartmentRepository departments) { this.repo = repo; this.departments = departments; }

    @GetMapping
    public List<Course> all() { return repo.findAll(); }

    @PostMapping
    public Course add(@RequestBody Course item) {
        if (!departments.existsById(item.departmentId)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown departmentId");
        item.id = null;
        return repo.save(item);
    }
}
