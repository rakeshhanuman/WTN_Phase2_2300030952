# Architecture

```mermaid
flowchart LR
  C[Client] --> G[API Gateway :8080]
  G --> S[Student :8081]
  G --> K[Course :8082]
  G --> M[Marks :8083]
  S -- Feign + Resilience4J --> K
  S -- student-events --> Q[[Kafka]]
  Q --> M
  M -- Feign --> S
  S --> D1[(student_db)]
  K --> D2[(course_db)]
  M --> D3[(marks_db)]
  S & K & M & G -.register.-> E[Eureka :8761]
```
