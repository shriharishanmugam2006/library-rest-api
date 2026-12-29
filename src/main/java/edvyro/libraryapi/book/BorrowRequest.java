package edvyro.libraryapi.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BorrowRequest(@NotBlank @Pattern(regexp = "M\\d{3}", message = "must look like M014") String memberId) {
}
