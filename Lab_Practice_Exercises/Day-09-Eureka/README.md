# Day 09 - Eureka and OpenFeign

## Exercises covered
- Eureka server, three registered services
- OpenFeign with Spring Cloud LoadBalancer

## How to run
Start MySQL (`docker compose up -d`, or your local MySQL with root/root).
Then start each in its own terminal, in this order:
```bash
cd eureka-server && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
```

Dashboard: http://localhost:8761

## Screenshots to add in `screenshots/`
- [ ] Eureka dashboard showing 3 services
- [ ] Feign call response
