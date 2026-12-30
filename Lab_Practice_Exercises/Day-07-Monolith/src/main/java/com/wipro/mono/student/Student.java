package com.wipro.mono.student;

import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "student_records")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String name;
    public Integer departmentId;
}
