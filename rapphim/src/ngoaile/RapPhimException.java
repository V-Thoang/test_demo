package ngoaile;

public class RapPhimException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RapPhimException(String message) {
        super(message);
    }

    public RapPhimException(String message, Throwable cause) {
        super(message, cause);
    }
}
