package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentRepository repo;
    public StudentController(StudentRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Student> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Student> one(@PathVariable Integer id) { return ResponseEntity.of(repo.findById(id)); }

    @PostMapping
    public Student add(@RequestBody Student s) { s.setStudentId(null); return repo.save(s); }

    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Integer id, @RequestBody Student s) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        s.setStudentId(id);
        return ResponseEntity.ok(repo.save(s));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { repo.deleteById(id); }

    @GetMapping("/department/{department}")
    public List<Student> byDepartment(@PathVariable String department) { return repo.findByDepartment(department); }

    @GetMapping("/name/{name}")
    public List<Student> byName(@PathVariable String name) { return repo.findByStudentName(name); }

    @GetMapping("/marks-above/{marks}")
    public List<Student> byMarks(@PathVariable double marks) { return repo.findByMarksGreaterThan(marks); }
}
