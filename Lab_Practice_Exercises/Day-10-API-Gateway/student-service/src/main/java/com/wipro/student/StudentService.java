package com.wipro.student;

import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }

    public List<Student> findAll() { return repo.findAll(); }

    public Student findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    public Student create(Student item) { item.setId(null); return repo.save(item); }

    public Student update(Integer id, Student item) { findById(id); item.setId(id); return repo.save(item); }

    public void delete(Integer id) { repo.delete(findById(id)); }
}
