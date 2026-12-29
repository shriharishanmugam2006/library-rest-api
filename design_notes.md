# How the pieces fit

```
HTTP -> BookController -> BookService -> BookRepository -> H2 database
        (thin: maps         (rules,        (Spring Data
         HTTP to calls)      transactions)  JPA)
                ^
   ApiExceptionHandler turns NotFound/Conflict/validation exceptions into 404/409/400 problem details
```

- Clients send `BookRequest` (validated), never the entity: they cannot set status or borrower directly.
- Only `/borrow` and `/return` change the loan fields.
- `@Version` on Book: if two borrow requests race, one gets an optimistic-locking error instead of both "winning".
  Map `ObjectOptimisticLockingFailureException` to 409 in the handler for full marks.
- `Clock` is a bean so "today" is the library's time zone, not the server's.

## Status codes
200 OK, 201 Created (+ Location), 204 No Content, 400 invalid input or JSON, 404 unknown id, 409 state conflict.
Never 500 for a user mistake.
