## Demo order
1. Introduction and problem statement
2. Architecture and database design (PROJECT.md)
3. Eureka dashboard
4. Login as admin, add a course, register a student
5. Show the Kafka notification on the dashboard
6. Login as student: write actions are hidden; Postman write returns 403
7. Stop course-service: circuit breaker fallback
8. Run tests, show the GitHub repository

## Tests
- `cd student-service && mvn test` (JUnit, Mockito)
- `cd frontend && npm test` (form validation)
- Postman collection (APIs, 401 and 403)

## GenAI use
| Use | What was done |
|---|---|
| Code generation and explanation | Claude generated the starter code |
| Debugging, test cases, documentation, review | Add your own prompts and what you changed |
