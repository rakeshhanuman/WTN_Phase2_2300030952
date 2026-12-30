package com.wipro.student;

import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.kafka.core.KafkaTemplate;

@Component
public class StudentProducer {
    private final KafkaTemplate<String, StudentEvent> kafka;
    public StudentProducer(KafkaTemplate<String, StudentEvent> kafka) { this.kafka = kafka; }

    public void publish(Student s) {
        kafka.send("student-events", String.valueOf(s.getId()), new StudentEvent(s.getId(), s.getStudentName(), s.getCourseId()));
    }
}
