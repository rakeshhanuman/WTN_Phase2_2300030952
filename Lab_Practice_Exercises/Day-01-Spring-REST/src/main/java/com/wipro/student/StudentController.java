package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private int nextId = 1;

    @GetMapping
    public Collection<Student> all() { return students.values(); }

    @GetMapping("/{id}")
    public ResponseEntity<Student> one(@PathVariable int id) {
        Student s = students.get(id);
        return s == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    @PostMapping
    public ResponseEntity<Student> add(@RequestBody Student s) {
        s.setStudentId(nextId++);
        students.put(s.getStudentId(), s);
        return ResponseEntity.status(HttpStatus.CREATED).body(s);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable int id, @RequestBody Student s) {
        if (!students.containsKey(id)) return ResponseEntity.notFound().build();
        s.setStudentId(id);
        students.put(id, s);
        return ResponseEntity.ok(s);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        return students.remove(id) == null ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
    }
}
