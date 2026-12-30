package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice  // @ControllerAdvice + @ResponseBody
public class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(StudentNotFoundException e) { return error(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler(DuplicateStudentException.class)
    public ResponseEntity<Map<String, Object>> duplicate(DuplicateStudentException e) { return error(HttpStatus.CONFLICT, e.getMessage()); }

    @ExceptionHandler(InvalidMarksException.class)
    public ResponseEntity<Map<String, Object>> marks(InvalidMarksException e) { return error(HttpStatus.BAD_REQUEST, e.getMessage()); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException e) {
        Map<String, String> fields = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST, fields);
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, Object message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "error", message));
    }
}
