package edvyro.libraryapi.book;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints (all JSON):
 *   GET    /api/books?q=          200 list (optional search in title or author)
 *   GET    /api/books/{id}        200 | 404
 *   POST   /api/books             201 + Location | 400 | 409
 *   PUT    /api/books/{id}        200 | 400 | 404 | 409
 *   DELETE /api/books/{id}        204 | 404 | 409 (borrowed)
 *   POST   /api/books/{id}/borrow 200 | 400 | 404 | 409   body: {"memberId": "M014"}
 *   POST   /api/books/{id}/return 200 | 404 | 409
 */
@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<Book> list(@RequestParam(required = false) String q) {
        return service.list(q);
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest body) {
        Book book = service.create(body);
        return ResponseEntity.created(URI.create("/api/books/" + book.getId())).body(book);
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable String id, @Valid @RequestBody BookRequest body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/borrow")
    public Book borrow(@PathVariable String id, @Valid @RequestBody BorrowRequest body) {
        return service.borrow(id, body.memberId());
    }

    @PostMapping("/{id}/return")
    public Book giveBack(@PathVariable String id) {
        return service.giveBack(id);
    }
}
