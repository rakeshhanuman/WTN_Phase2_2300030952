# Day 12 - Apache Kafka

## Exercises covered
- Broker, student-events topic
- Producer in Student Service, consumer in Marks Service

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

POST a student, then check the marks-service console and GET /api/marks.

Flow: Student Registration -> Producer -> student-events -> Consumer -> Marks Service

## Screenshots to add in `screenshots/`
- [ ] Topic created
- [ ] Consumer log line
- [ ] New marks record
