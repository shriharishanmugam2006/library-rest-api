# Library REST API

Spring Boot API for a library, with an H2 database, input checks, error handling and tests.

## Run
    mvn spring-boot:run
    mvn test

Base URL: http://localhost:8080. Data resets on restart.

## Endpoints with example requests
| Endpoint | Example request | Success | Errors |
|---|---|---|---|
| List or search | `GET /api/books?q=clean` | 200 | |
| Get one | `GET /api/books/B001` | 200 | 404 |
| Add | `POST /api/books` | 201 | 400, 409 |
| Update | `PUT /api/books/B001` | 200 | 400, 404, 409 |
| Delete | `DELETE /api/books/B001` | 204 | 404, 409 |
| Borrow | `POST /api/books/B001/borrow` | 200 | 400, 404, 409 |
| Return | `POST /api/books/B002/return` | 200 | 404, 409 |

Body for add and update:

    {"id": "B101", "title": "Monsoon Data Stories", "author": "R. Kulkarni", "category": "Data", "publishedYear": 2021}

For update, the id must match the one in the path.

Body for borrow:

    {"memberId": "M101"}

Example error:

    {"type": "about:blank", "title": "Conflict", "status": 409, "detail": "B001 is already borrowed"}

## Design
Controller handles HTTP, service holds the rules, repository stores books in H2.
