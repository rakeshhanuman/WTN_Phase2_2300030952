package com.wipro.course;

import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }

    public List<Course> findAll() { return repo.findAll(); }

    public Course findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + id));
    }

    public Course create(Course item) { item.setId(null); return repo.save(item); }

    public Course update(Integer id, Course item) { findById(id); item.setId(id); return repo.save(item); }

    public void delete(Integer id) { repo.delete(findById(id)); }
}
