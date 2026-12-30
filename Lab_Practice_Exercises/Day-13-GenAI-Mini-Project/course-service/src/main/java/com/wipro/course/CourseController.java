package com.wipro.course;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service) { this.service = service; }

    @GetMapping
    public List<Course> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Course one(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public Course add(@RequestBody Course item) { return service.create(item); }

    @PutMapping("/{id}")
    public Course update(@PathVariable Integer id, @RequestBody Course item) { return service.update(id, item); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { service.delete(id); }
}
