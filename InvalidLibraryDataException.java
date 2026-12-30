// This exception is used when the user enters invalid library data.
public class InvalidLibraryDataException extends Exception {

    public InvalidLibraryDataException(String message) {//constructor sends the error message.
        super(message);
    }
}
