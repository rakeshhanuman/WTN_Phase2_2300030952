package com.wipro.student;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repo;
    @Mock StudentProducer producer;
    @InjectMocks StudentService service;

    @Test
    void createSavesAndPublishesEvent() {
        Student s = new Student();
        when(repo.save(s)).thenReturn(s);
        service.create(s);
        verify(producer).publish(s);
    }

    @Test
    void missingStudentThrows() {
        when(repo.findById(5)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(5));
    }
}
