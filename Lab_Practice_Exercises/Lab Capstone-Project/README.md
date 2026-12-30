# Capstone - Student Management (Full Stack)

## Exercises covered
- Microservices, MySQL, Eureka, Gateway, Feign
- JWT with Admin, Faculty, Student roles
- Kafka events and notifications, Resilience4J
- React frontend, tests, documentation

## How to run
```bash
docker compose up -d
```
Start in separate terminals, in order: eureka-server, course-service, student-service, marks-service, api-gateway (`mvn spring-boot:run`). Then:
```bash
cd frontend
npm install
npm run dev
```
Demo logins: admin/admin123, faculty/faculty123, student/student123

## Screenshots to add in `screenshots/`
- [ ] Login
- [ ] Dashboard with notification
- [ ] Student, course, marks pages
- [ ] Eureka dashboard
- [ ] 401 and 403 in Postman
- [ ] Circuit breaker fallback
- [ ] Tests passing
