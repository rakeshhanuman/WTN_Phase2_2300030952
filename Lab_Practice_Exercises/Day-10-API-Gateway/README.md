# Day 10 - Spring Cloud Gateway

## Exercises covered
- Routes for students, courses, marks using lb:// discovery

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

## Direct vs gateway
| Direct | Gateway |
|---|---|
| http://localhost:8081/api/students | http://localhost:8080/api/students |
| Client must know every port | One entry point |
| Cross-cutting rules repeated per service | Can be applied in one place |
| One less network hop | One extra hop |

## Screenshots to add in `screenshots/`
- [ ] Request through gateway
- [ ] Same request direct
- [ ] Eureka dashboard with gateway
