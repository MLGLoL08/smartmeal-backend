package at.smartmeal.backend.exception;

public class ResourceInUseException extends RuntimeException {
    public ResourceInUseException() {
      super("Resource is currently in use.");
    }

    public ResourceInUseException(String message) {
        super(message);
    }
}
