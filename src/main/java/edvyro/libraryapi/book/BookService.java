package edvyro.libraryapi.book;

import edvyro.libraryapi.error.ConflictException;
import edvyro.libraryapi.error.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The rules. Controllers stay thin: they translate HTTP to these calls and back. */
@Service
@Transactional
public class BookService {
    public static final int LOAN_DAYS = 14;

    private final BookRepository repository;
    private final Clock clock;

    public BookService(BookRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Done as an example: all books by id, or a search in title and author. */
    @Transactional(readOnly = true)
    public List<Book> list(String q) {
        if (q == null || q.isBlank()) {
            return repository.findAll(Sort.by("id"));
        }
        return repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q.trim(), q.trim());
    }

    @Transactional(readOnly = true)
    public Book get(String id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("No book with ID " + id));
    }

    public Book create(BookRequest r) {
        if (repository.existsById(r.id())) {
            throw new ConflictException("A book with ID " + r.id() + " exists");
        }
        return repository.save(new Book(r.id(), r.title(), r.author(), r.category(), r.publishedYear()));
    }

    public Book update(String id, BookRequest r) {
        Book book = get(id);
        if (!id.equals(r.id())) {
            throw new ConflictException("The ID in the body must match the path");
        }
        book.setTitle(r.title());
        book.setAuthor(r.author());
        book.setCategory(r.category());
        book.setPublishedYear(r.publishedYear());
        return book;
    }

    public void delete(String id) {
        Book book = get(id);
        if (book.getStatus() == Book.Status.BORROWED) {
            throw new ConflictException(id + " is borrowed and cannot be deleted");
        }
        repository.delete(book);
    }

    public Book borrow(String id, String memberId) {
        Book book = get(id);
        if (book.getStatus() != Book.Status.AVAILABLE) {
            throw new ConflictException(id + " is already borrowed");
        }
        book.lendTo(memberId, LocalDate.now(clock).plusDays(LOAN_DAYS));
        return book;
    }

    public Book giveBack(String id) {
        Book book = get(id);
        if (book.getStatus() != Book.Status.BORROWED) {
            throw new ConflictException(id + " is not borrowed");
        }
        book.giveBack();
        return book;
    }
}
