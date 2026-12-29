package edvyro.libraryapi.book;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What a client may send to create or update a book. Status and borrower are NOT here: only borrow/return change them. */
public record BookRequest(
        @NotBlank @Pattern(regexp = "B\\d{3}", message = "must look like B001") String id,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 120) String author,
        @NotBlank @Size(max = 60) String category,
        @Min(1450) @Max(2100) int publishedYear) {
}
