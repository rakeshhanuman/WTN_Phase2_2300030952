package com.wipro.mono.course;

import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "course_records")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String title;
    public Integer departmentId;
}
