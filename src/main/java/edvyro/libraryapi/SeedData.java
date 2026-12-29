package edvyro.libraryapi;

import edvyro.libraryapi.book.Book;
import edvyro.libraryapi.book.BookRepository;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Loads data/library-records-sample.csv into an empty database at start-up (fine for H2 in memory). */
@Component
public class SeedData implements CommandLineRunner {
    private final BookRepository repository;

    public SeedData(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return;
        }
        var resource = new ClassPathResource("data/library-records-sample.csv");
        try (var reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine(); // header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] c = line.split(",", -1);
                Book book = new Book(c[0], c[1], c[2], c[3], Integer.parseInt(c[4]));
                if ("borrowed".equals(c[5])) {
                    book.lendTo(c[6], LocalDate.parse(c[7]));
                }
                repository.save(book);
            }
        }
    }
}
