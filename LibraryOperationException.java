// This exception is used when a library operation cannot be completed.
public class LibraryOperationException extends RuntimeException {

    public LibraryOperationException(String message) {// Sends the error message to the parent RuntimeException
        super(message);
    }
}
