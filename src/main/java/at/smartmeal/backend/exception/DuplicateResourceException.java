package at.smartmeal.backend.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException() {
        super("Resource already exists.");
    }
    public DuplicateResourceException(String message) {
        super(message);
    }
}
