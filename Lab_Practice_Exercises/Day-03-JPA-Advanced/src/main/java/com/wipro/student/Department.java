package com.wipro.student;

import java.util.*;
import jakarta.persistence.*;

@Entity
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    @OneToMany(mappedBy = "departmentRef")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Student> students = new ArrayList<>();

    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
