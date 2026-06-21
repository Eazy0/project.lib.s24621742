package Exception;

public class FileAccessException extends RuntimeException {

    public FileAccessException(String message, Throwable e) {
        super(message, e);
    }
}
