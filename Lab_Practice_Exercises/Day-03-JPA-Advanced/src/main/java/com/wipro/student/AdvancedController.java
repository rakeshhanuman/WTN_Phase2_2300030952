package com.wipro.student;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/advanced")
public class AdvancedController {
    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public AdvancedController(StudentRepository s, DepartmentRepository d, CourseRepository c) {
        students = s; departments = d; courses = c;
    }

    // e.g. /advanced/page?page=0&size=5&sortBy=studentName  (or sortBy=marks)
    @GetMapping("/page")
    public Page<Student> page(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "5") int size,
                              @RequestParam(defaultValue = "studentName") String sortBy) {
        return students.findAll(PageRequest.of(page, size, Sort.by(sortBy)));
    }

    @GetMapping("/department/{name}")
    public Page<Student> department(@PathVariable String name, Pageable pageable) {
        return students.findByDepartment(name, pageable);
    }

    @PostMapping("/departments")
    public Department addDepartment(@RequestBody Department d) { return departments.save(d); }

    @PostMapping("/courses")
    public Course addCourse(@RequestBody Course c) { return courses.save(c); }

    @PutMapping("/students/{sid}/department/{did}")
    public Student assignDepartment(@PathVariable Integer sid, @PathVariable Integer did) {
        Student s = students.findById(sid).orElseThrow();
        s.setDepartmentRef(departments.findById(did).orElseThrow());
        return students.save(s);
    }

    @PutMapping("/students/{sid}/courses/{cid}")
    public Student enrol(@PathVariable Integer sid, @PathVariable Integer cid) {
        Student s = students.findById(sid).orElseThrow();
        s.getCourses().add(courses.findById(cid).orElseThrow());
        return students.save(s);
    }

    @GetMapping("/marks")
    public List<Student> range(@RequestParam double min, @RequestParam double max) { return students.findInMarksRange(min, max); }

    @GetMapping("/course/{title}")
    public List<Student> byCourse(@PathVariable String title) { return students.findByCourseTitle(title); }

    @GetMapping("/averages")
    public List<Object[]> averages() { return students.averageMarksByDepartment(); }
}
