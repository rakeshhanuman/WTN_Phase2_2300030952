package com.wipro.mono.department;

import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "department_records")
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String name;
}
