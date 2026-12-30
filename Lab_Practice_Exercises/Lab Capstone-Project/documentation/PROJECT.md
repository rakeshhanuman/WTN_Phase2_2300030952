# Student Management System

## Problem statement
Colleges need one place to register students, manage courses and record marks, with access controlled by role.

## Modules
- Frontend: Login, Dashboard, Student Registration, Course Management, Marks Management
- Services: student (8081), course (8082), marks (8083), gateway (8080), Eureka (8761)
- Kafka event: `student-events` {studentId, studentName, courseId}

## Architecture
```mermaid
flowchart LR
  UI[React] --> G[API Gateway]
  G --> S[Student + Auth]
  G --> C[Course]
  G --> M[Marks]
  S -- Feign + circuit breaker --> C
  M -- Feign --> S
  S -- student-events --> K[[Kafka]] --> M
  S --> D1[(student_db)]
  C --> D2[(course_db)]
  M --> D3[(marks_db)]
  S & C & M & G -.-> E[Eureka]
```

## Database design
| Table | Columns |
|---|---|
| student_records | id, student_name, department, email, course_id |
| course_records | id, title, instructor, credits |
| marks_records | id, student_id, course_id, score |
| notification | id, message |

## REST endpoints
- POST /api/auth/login
- GET, POST /api/students; GET, PUT, DELETE /api/students/{id}; GET /api/students/{id}/course
- GET, POST /api/courses; GET, PUT, DELETE /api/courses/{id}
- GET, POST /api/marks; GET, PUT, DELETE /api/marks/{id}; GET /api/marks/{id}/report; GET /api/marks/notifications

## Roles
| Action | Admin | Faculty | Student |
|---|---|---|---|
| Read | yes | yes | yes |
| Add or edit students | yes | yes | no |
| Add, edit, delete courses | yes | no | no |
| Add, edit, delete marks | yes | yes | no |
| Delete students | yes | no | no |

## Known limitations (practice project)
- Demo users are held in memory; a real system needs a user table.
- A STUDENT can read all records, not only their own.
- The token is kept in sessionStorage, which injected scripts could read; production should prefer an HttpOnly cookie.
- Set `JWT_SECRET` to your own value outside local practice.
