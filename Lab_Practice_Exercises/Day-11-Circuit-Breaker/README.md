# Day 11 - Resilience4J

## Exercises covered
- Circuit breaker, failure threshold, wait duration, fallback

## How to run
Start MySQL (`docker compose up -d`, or your local MySQL with root/root).
Then start each in its own terminal, in this order:
```bash
cd eureka-server && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## Demo
1. Create a course, then a student with `courseId: 1`.
2. GET /api/students/1/course: real course. State is CLOSED.
3. Stop course-service and call it 5 times: fallback. State becomes OPEN.
4. Wait 10 seconds: state becomes HALF_OPEN.
5. Restart course-service (allow time to re-register) and call twice: CLOSED.

State: http://localhost:8081/actuator/circuitbreakers

## Screenshots to add in `screenshots/`
- [ ] CLOSED
- [ ] Fallback response
- [ ] OPEN
- [ ] HALF_OPEN
