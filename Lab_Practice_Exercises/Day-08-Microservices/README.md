# Day 08 - Monolith to Microservices

## Exercises covered
- Three independent apps: ports 8081, 8082, 8083
- Own controller, service and database each
- Postman collection

## How to run
Start MySQL (`docker compose up -d`, or your local MySQL with root/root).
Then start each in its own terminal, in this order:
```bash
cd course-service && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
```

## Screenshots to add in `screenshots/`
- [ ] Each service running
- [ ] Postman result for each service
- [ ] Three databases in MySQL
