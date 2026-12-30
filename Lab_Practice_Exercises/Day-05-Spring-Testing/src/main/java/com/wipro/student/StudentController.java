package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @GetMapping
    public List<Student> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Student one(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student add(@Valid @RequestBody Student s) { return service.create(s); }

    @PutMapping("/{id}")
    public Student update(@PathVariable Integer id, @Valid @RequestBody Student s) { return service.update(id, s); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) { service.delete(id); }
}
