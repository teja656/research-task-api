# Research Task API

A Spring Boot REST API for tracking literature reviews, experiments, and report milestones in a student research project. The repository contains only a local demo and synthetic examples.

## Stack and design

Java 17+, Spring Boot, Spring Web, Jakarta Bean Validation, Spring Data JPA/Hibernate, Maven, and SQL. The default H2 database persists to disk; it does not require a database server.

```text
JSON request → TaskController → TaskService → TaskRepository → SQL database
```

Request and response records keep the HTTP contract separate from the database entity. The service owns transactions. Listing is paginated, capped at 100 records per request, sorted by descending ID, and optionally filtered using an index on status.

## Run locally

Prerequisites: JDK 17 or newer and Maven 3.6.3 or newer.

```bash
mvn clean verify
java -jar target/research-task-api-1.0.0.jar
```

The server binds to `127.0.0.1:8080`. Data is stored under `./data` by default. Do not commit the database directory. To demonstrate persistence, create a task, stop the server, run the same command again from the same directory, and fetch the original task ID.

| Method | Endpoint | Result |
|---|---|---|
| POST | `/api/tasks` | Create, 201 and a Location header |
| GET | `/api/tasks?status=TODO&page=0&size=20` | Filter and paginate, 200 |
| GET | `/api/tasks/{id}` | Read one record, 200 or 404 |
| PUT | `/api/tasks/{id}` | Replace a record, 200 or 404 |
| DELETE | `/api/tasks/{id}` | Delete, 204 or 404 |

The fields are a required title (up to 120 characters) and status (`TODO`, `IN_PROGRESS`, or `DONE`), plus an optional description and ISO date. Invalid fields, JSON, and pagination return 400. PUT is a full replacement, so omitted optional fields are cleared.

```bash
curl -i -X POST http://127.0.0.1:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Review five papers","status":"TODO","dueDate":"2027-01-12"}'
curl 'http://127.0.0.1:8080/api/tasks?status=TODO&page=0&size=5'
```

For a quick demo, copy the ID from the POST response, change the task to DONE with PUT, and show that the DONE filter returns it and the TODO filter does not. Then submit a blank title to demonstrate validation.

## Tests and limits

`mvn test` runs HTTP integration tests through Spring MVC and a real in-memory H2 database. Coverage includes create/read, location header, filtering and pagination, update/delete, missing IDs, malformed fields, and invalid query parameters.

This is a local portfolio project, not a multi-user production system. It intentionally does not include authentication, user roles, schema migrations, or concurrent edit conflict resolution. A PostgreSQL driver is included for experimentation; PostgreSQL is not part of the verified test suite.
