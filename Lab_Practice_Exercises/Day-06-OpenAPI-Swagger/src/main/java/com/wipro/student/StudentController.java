package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Student management APIs")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @Operation(summary = "List students", description = "Returns every student")
    @ApiResponse(responseCode = "200", description = "Success")
    @GetMapping
    public List<Student> all() { return service.findAll(); }

    @Operation(summary = "Get a student", description = "Find one student by id")
    @ApiResponse(responseCode = "200", description = "Found")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public Student one(@Parameter(description = "Student id", example = "1") @PathVariable Integer id) { return service.findById(id); }

    @Operation(summary = "Create a student", description = "Registers a new student")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "409", description = "Duplicate email")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student add(@Valid @RequestBody Student s) { return service.create(s); }

    @Operation(summary = "Update a student", description = "Replaces student details")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "409", description = "Duplicate email")
    @PutMapping("/{id}")
    public Student update(@Parameter(description = "Student id", example = "1") @PathVariable Integer id, @Valid @RequestBody Student s) { return service.update(id, s); }

    @Operation(summary = "Delete a student", description = "Removes a student by id")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Student id", example = "1") @PathVariable Integer id) { service.delete(id); }
}
