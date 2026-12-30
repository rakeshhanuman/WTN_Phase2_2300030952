# Day 13 - GenAI and Backend Mini Project

## Exercises covered
- Exercises 1-4: genai/GENAI_EXERCISES.md
- Exercise 5: mini project with Eureka, Gateway, Resilience4J, Kafka, MySQL, Swagger, JUnit/Mockito

## How to run
Start MySQL (`docker compose up -d`, or your local MySQL with root/root).
`docker compose up -d` also starts Kafka on 9092. Create the topic:
```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --create --if-not-exists --topic student-events --bootstrap-server localhost:9092
```
Then start each in its own terminal, in this order:
```bash
cd eureka-server && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

Swagger: http://localhost:8081/swagger-ui.html (also 8082, 8083)

Tests: `cd student-service && mvn test`

## Screenshots to add in `screenshots/`
- [ ] Eureka dashboard
- [ ] Swagger UI
- [ ] Tests passing
- [ ] End-to-end registration
