package service;

/** Thrown when the signed in user is not allowed to do the action. */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
