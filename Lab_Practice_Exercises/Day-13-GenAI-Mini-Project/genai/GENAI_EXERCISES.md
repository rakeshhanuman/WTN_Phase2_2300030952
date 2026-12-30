# GenAI exercises (assistant: Claude)

## 1. REST API test cases
| Case | Request | Expected |
|---|---|---|
| Create valid student | POST /api/students | 200 with id |
| List students | GET /api/students | 200 array |
| Missing id | GET /api/students/999 | 404 |
| Update existing | PUT /api/students/1 | 200 |
| Delete missing | DELETE /api/students/999 | 404 |

## 2. Explaining an exception
`LazyInitializationException: could not initialize proxy - no Session`
- Cause: a lazy relationship is read after the persistence session has closed.
- Debug: find the field named in the stack trace; load it inside a `@Transactional` method, use `join fetch`, or return a DTO.

## 3. SQL queries (checked on SQLite; re-run on MySQL)
```sql
CREATE TABLE students (id INTEGER PRIMARY KEY, name VARCHAR(100), department VARCHAR(50), marks DOUBLE);
INSERT INTO students VALUES (1,'Asha','CSE',82),(2,'Ravi','ECE',35),(3,'Meena','CSE',91);
```
```sql
SELECT name FROM students WHERE marks > 40 ORDER BY marks DESC;
```
Result: `[('Meena',), ('Asha',)]`

```sql
SELECT department, AVG(marks) FROM students GROUP BY department;
```
Result: `[('CSE', 86.5), ('ECE', 35.0)]`

```sql
SELECT name FROM students WHERE marks = (SELECT MAX(marks) FROM students);
```
Result: `[('Meena',)]`

## 4. Service class review: StudentService
- Request entity is accepted directly; a DTO with validation would be safer.
- The database save and the Kafka send are not atomic; an outbox table would fix that.
- `findAll()` should be paginated as data grows.
- Add logging for create, update and delete.
