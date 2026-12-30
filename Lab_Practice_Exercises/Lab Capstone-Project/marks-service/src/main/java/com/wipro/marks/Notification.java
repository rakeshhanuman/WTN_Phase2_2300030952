package com.wipro.marks;

import java.util.*;
import jakarta.persistence.*;

@Entity
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String message;

    public Notification() { }
    public Notification(String message) { this.message = message; }
}
