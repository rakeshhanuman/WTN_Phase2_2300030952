package com.wipro.student;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(double marks);

    Page<Student> findByDepartment(String department, Pageable pageable);

    @Query("select s from Student s where s.marks between :min and :max order by s.marks desc")
    List<Student> findInMarksRange(@Param("min") double min, @Param("max") double max);

    @Query("select s from Student s join s.courses c where c.title = :title")
    List<Student> findByCourseTitle(@Param("title") String title);

    @Query("select s.department, avg(s.marks) from Student s group by s.department")
    List<Object[]> averageMarksByDepartment();
}
