package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @GetMapping
    public List<Student> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Student one(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public Student add(@RequestBody Student item) { return service.create(item); }

    @PutMapping("/{id}")
    public Student update(@PathVariable Integer id, @RequestBody Student item) { return service.update(id, item); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { service.delete(id); }
}
