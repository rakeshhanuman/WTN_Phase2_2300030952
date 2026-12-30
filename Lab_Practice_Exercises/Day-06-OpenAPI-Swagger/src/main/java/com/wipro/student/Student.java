package com.wipro.student;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "students")
@io.swagger.v3.oas.annotations.media.Schema(description = "Student record")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studentId;
    @NotBlank(message = "Student name cannot be empty")
    private String studentName;
    private String department;
    @NotBlank(message = "Email is required") @Email(message = "Email must be valid")
    private String email;
    @DecimalMin(value = "0", message = "Marks must be at least 0") @DecimalMax(value = "100", message = "Marks must be at most 100")
    private double marks;

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
}
