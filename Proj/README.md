# Study Planner

Individual project: a Spring Boot REST API + simple web interface for managing a tree of study material.

```
Course → Chapter → Topic → [Note, Link, Difficulty (1-5), Study time (mins)]
```

## Run

```bash
./gradlew bootRun
```

- Web interface: http://localhost:8081
- H2 console: http://localhost:8081/h2-console (JDBC URL `jdbc:h2:file:./data/studydb`, user `sa`)

An example course ("Design Patterns") is inserted on the first start.

## REST API

| Feature | Method | URL |
|---|---|---|
| add course | POST | `/api/courses` |
| add chapter | POST | `/api/courses/{courseId}/chapters` |
| add topic | POST | `/api/chapters/{chapterId}/topics` |
| view all courses (full tree) | GET | `/api/courses` |
| view one course tree | GET | `/api/courses/{courseId}` |
| view chapter | GET | `/api/chapters/{chapterId}` |
| view topic | GET | `/api/chapters/topics/{topicId}` |
| summary of a course | GET | `/api/courses/{courseId}/summary` |
| summary of all courses | GET | `/api/courses/summary` |

Example:

```bash
curl -X POST localhost:8081/api/courses -H 'Content-Type: application/json' \
     -d '{"name":"Algorithms","description":"Sorting and searching"}'
```

## Tech

Spring Boot 4 (Web MVC, Data JPA), H2 database, Lombok, plain HTML/CSS/JS frontend.

## Git branches

Each functionality was developed on its own branch and merged into `main`:
`feature/model`, `feature/add`, `feature/view`, `feature/summary`, `feature/ui`.
