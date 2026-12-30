package com.wipro.student;

import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(double marks);
    boolean existsByEmail(String email);
    boolean existsByEmailAndStudentIdNot(String email, Integer studentId);
}
