package service;

/** Thrown when the user typed something the business rules do not allow. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
