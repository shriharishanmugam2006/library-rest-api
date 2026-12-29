package edvyro.libraryapi.error;

/** The request is valid but clashes with the current state (duplicate ID, already borrowed, not borrowed). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
