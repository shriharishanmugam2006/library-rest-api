# Library API documentation (fill in the examples from real responses)

Base URL: `http://localhost:8080` (or your deployed URL). All bodies are JSON.

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| GET | /api/books?q= | | 200 list | |
| GET | /api/books/{id} | | 200 | 404 |
| POST | /api/books | BookRequest | 201 + Location | 400, 409 |
| PUT | /api/books/{id} | BookRequest | 200 | 400, 404, 409 |
| DELETE | /api/books/{id} | | 204 | 404, 409 (borrowed) |
| POST | /api/books/{id}/borrow | {"memberId": "M014"} | 200 | 400, 404, 409 |
| POST | /api/books/{id}/return | | 200 | 404, 409 |

## BookRequest
| Field | Rule |
|---|---|
| id | B and three digits, e.g. B101 |
| title, author | required, up to 120 characters |
| category | required, up to 60 characters |
| publishedYear | 1450 to 2100 |

## Errors (problem details)
```json
{"type": "about:blank", "title": "Conflict", "status": 409, "detail": "B001 is already borrowed"}
```

## Examples
For each endpoint paste one real request and response (from api.http or curl).

### GET /api/books/B001
```
(request and response)
```
