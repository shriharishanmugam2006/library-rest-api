package edvyro.libraryapi.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.LocalDate;

/** A book row in the database. The API never takes this class directly from clients (see BookRequest). */
@Entity
public class Book {
    public enum Status { AVAILABLE, BORROWED }

    @Id
    @Column(length = 10)
    private String id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 120)
    private String author;

    @Column(nullable = false, length = 60)
    private String category;

    private int publishedYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status = Status.AVAILABLE;

    @Column(length = 10)
    private String borrowerId;

    private LocalDate dueDate;

    @Version
    private long version; // stops two requests from borrowing the same book at the same moment

    protected Book() {
        // for JPA
    }

    public Book(String id, String title, String author, String category, int publishedYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publishedYear = publishedYear;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getPublishedYear() { return publishedYear; }
    public Status getStatus() { return status; }
    public String getBorrowerId() { return borrowerId; }
    public LocalDate getDueDate() { return dueDate; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }

    public void lendTo(String memberId, LocalDate due) {
        this.status = Status.BORROWED;
        this.borrowerId = memberId;
        this.dueDate = due;
    }

    public void giveBack() {
        this.status = Status.AVAILABLE;
        this.borrowerId = null;
        this.dueDate = null;
    }
}
