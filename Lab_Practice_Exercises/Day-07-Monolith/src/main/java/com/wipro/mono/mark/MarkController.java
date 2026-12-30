package com.wipro.mono.mark;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import com.wipro.mono.student.StudentRepository;
import com.wipro.mono.course.CourseRepository;

@RestController
@RequestMapping("/marks")
public class MarkController {
    private final MarkRepository repo;
    private final StudentRepository students;
    private final CourseRepository courses;

    public MarkController(MarkRepository repo, StudentRepository students, CourseRepository courses) { this.repo = repo; this.students = students; this.courses = courses; }

    @GetMapping
    public List<Mark> all() { return repo.findAll(); }

    @PostMapping
    public Mark add(@RequestBody Mark item) {
        if (!students.existsById(item.studentId)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown studentId");
        if (!courses.existsById(item.courseId)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown courseId");
        item.id = null;
        return repo.save(item);
    }
}
