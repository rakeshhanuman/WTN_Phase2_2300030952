package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentCourseController {
    private final StudentService students;
    private final CourseClient courses;

    public StudentCourseController(StudentService students, CourseClient courses) {
        this.students = students; this.courses = courses;
    }

    @GetMapping("/{id}/course")
    public CourseDto course(@PathVariable Integer id) {
        return courses.getCourse(students.findById(id).getCourseId());
    }
}
