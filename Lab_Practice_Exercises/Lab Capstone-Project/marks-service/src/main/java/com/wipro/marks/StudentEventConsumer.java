package com.wipro.marks;

import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.KafkaListener;

@Component
public class StudentEventConsumer {
    private final MarksRepository repo;
    private final NotificationRepository notifications;
    public StudentEventConsumer(MarksRepository repo, NotificationRepository notifications) { this.repo = repo; this.notifications = notifications; }

    @KafkaListener(topics = "student-events",
        properties = {
            "value.deserializer=org.springframework.kafka.support.serializer.JsonDeserializer",
            "spring.json.use.type.headers=false",
            "spring.json.value.default.type=com.wipro.marks.StudentEvent"
        })
    public void onStudentRegistered(StudentEvent event) {
        System.out.println("Received registration: " + event);
        Marks m = new Marks();
        m.setStudentId(event.studentId());
        m.setCourseId(event.courseId());
        m.setScore(0.0);   // placeholder until marks are entered
        repo.save(m);
        notifications.save(new Notification("New student registered: " + event.studentName()));
    }
}
