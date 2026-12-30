package com.wipro.student;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repo;
    @InjectMocks StudentService service;

    private Student sample() {
        Student s = new Student();
        s.setStudentName("Asha");
        s.setEmail("asha@example.com");
        s.setMarks(80);
        return s;
    }

    @Test
    void createsStudent() {
        Student s = sample();
        when(repo.save(s)).thenReturn(s);
        assertEquals("Asha", service.create(s).getStudentName());
        verify(repo).save(s);
    }

    @Test
    void retrievesStudent() {
        when(repo.findById(1)).thenReturn(Optional.of(sample()));
        assertEquals("Asha", service.findById(1).getStudentName());
    }

    @Test
    void throwsWhenStudentNotFound() {
        when(repo.findById(9)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.findById(9));
    }

    @Test
    void deletesStudent() {
        Student s = sample();
        when(repo.findById(1)).thenReturn(Optional.of(s));
        service.delete(1);
        verify(repo).delete(s);
    }
}
