package com.wipro.marks;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marks")
public class ReportController {
    private final MarksService marks;
    private final StudentClient students;

    public ReportController(MarksService marks, StudentClient students) { this.marks = marks; this.students = students; }

    @GetMapping("/{id}/report")
    public Map<String, Object> report(@PathVariable Integer id) {
        Marks m = marks.findById(id);
        return Map.of("marks", m, "student", students.getStudent(m.getStudentId()));
    }
}
