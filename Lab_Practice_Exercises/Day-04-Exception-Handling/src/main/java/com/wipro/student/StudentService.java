package com.wipro.student;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }

    public List<Student> findAll() { return repo.findAll(); }

    public Student findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found: " + id));
    }

    public Student create(Student s) {
        checkMarks(s.getMarks());
        if (repo.existsByEmail(s.getEmail())) throw new DuplicateStudentException("Email already registered: " + s.getEmail());
        s.setStudentId(null);
        return repo.save(s);
    }

    public Student update(Integer id, Student s) {
        findById(id);
        checkMarks(s.getMarks());
        if (repo.existsByEmailAndStudentIdNot(s.getEmail(), id)) throw new DuplicateStudentException("Email already registered: " + s.getEmail());
        s.setStudentId(id);
        return repo.save(s);
    }

    public void delete(Integer id) { repo.delete(findById(id)); }

    private void checkMarks(double marks) {
        if (marks < 0 || marks > 100) throw new InvalidMarksException("Marks must be between 0 and 100");
    }
}
