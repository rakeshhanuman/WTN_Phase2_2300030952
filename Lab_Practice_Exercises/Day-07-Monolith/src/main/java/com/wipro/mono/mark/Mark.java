package com.wipro.mono.mark;

import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "mark_records")
public class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public Integer studentId;
    public Integer courseId;
    public double score;
}
