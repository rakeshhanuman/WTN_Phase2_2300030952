package com.wipro.student;

import java.util.*;
import jakarta.persistence.*;

@Entity
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String city;

    public Integer getId() { return id; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
