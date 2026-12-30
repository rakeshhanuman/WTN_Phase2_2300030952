# Monolithic architecture

```mermaid
flowchart TB
  Client --> App
  subgraph App[Single Spring Boot application :8080]
    Student --> Department
    Course --> Department
    Marks --> Student
    Marks --> Course
  end
  App --> DB[(monolithdb)]
```

## Module dependencies
| Module | Depends on |
|---|---|
| Department | none |
| Course | Department |
| Student | Department |
| Marks | Student, Course |

## Monolith vs microservices
| Point | Monolith | Microservices |
|---|---|---|
| Deployment | One unit | Each service separately |
| Database | Usually shared | One per service |
| Communication | Method calls | HTTP or messaging |
| Scaling | Whole application | Only the busy service |
| Failure | One fault can stop everything | Can be isolated |
| Complexity | Simple to start | More infrastructure to run |
