package com.wipro.student;

import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {
    private final StudentRepository repo;
    private final StudentProducer producer;
    public StudentService(StudentRepository repo, StudentProducer producer) { this.repo = repo; this.producer = producer; }

    public List<Student> findAll() { return repo.findAll(); }

    public Student findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    public Student create(Student item) {
        item.setId(null);
        Student saved = repo.save(item);
        producer.publish(saved);
        return saved;
    }

    public Student update(Integer id, Student item) { findById(id); item.setId(id); return repo.save(item); }

    public void delete(Integer id) { repo.delete(findById(id)); }
}
