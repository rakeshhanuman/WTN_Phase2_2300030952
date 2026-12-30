package com.wipro.marks;

import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarksService {
    private final MarksRepository repo;
    public MarksService(MarksRepository repo) { this.repo = repo; }

    public List<Marks> findAll() { return repo.findAll(); }

    public Marks findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marks not found: " + id));
    }

    public Marks create(Marks item) { item.setId(null); return repo.save(item); }

    public Marks update(Integer id, Marks item) { findById(id); item.setId(id); return repo.save(item); }

    public void delete(Integer id) { repo.delete(findById(id)); }
}
