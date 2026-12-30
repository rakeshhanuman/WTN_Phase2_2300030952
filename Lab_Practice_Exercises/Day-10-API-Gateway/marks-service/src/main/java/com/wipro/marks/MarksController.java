package com.wipro.marks;

import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marks")
public class MarksController {
    private final MarksService service;
    public MarksController(MarksService service) { this.service = service; }

    @GetMapping
    public List<Marks> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Marks one(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public Marks add(@RequestBody Marks item) { return service.create(item); }

    @PutMapping("/{id}")
    public Marks update(@PathVariable Integer id, @RequestBody Marks item) { return service.update(id, item); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { service.delete(id); }
}
