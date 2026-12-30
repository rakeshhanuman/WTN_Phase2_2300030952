package com.wipro.mono.department;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/departments")
public class DepartmentController {
    private final DepartmentRepository repo;

    public DepartmentController(DepartmentRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Department> all() { return repo.findAll(); }

    @PostMapping
    public Department add(@RequestBody Department item) {
        item.id = null;
        return repo.save(item);
    }
}
