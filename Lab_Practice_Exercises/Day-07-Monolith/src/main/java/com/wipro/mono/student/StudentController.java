package com.wipro.mono.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import com.wipro.mono.department.DepartmentRepository;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentRepository repo;
    private final DepartmentRepository departments;

    public StudentController(StudentRepository repo, DepartmentRepository departments) { this.repo = repo; this.departments = departments; }

    @GetMapping
    public List<Student> all() { return repo.findAll(); }

    @PostMapping
    public Student add(@RequestBody Student item) {
        if (!departments.existsById(item.departmentId)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown departmentId");
        item.id = null;
        return repo.save(item);
    }
}
