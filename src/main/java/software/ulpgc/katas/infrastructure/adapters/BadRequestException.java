package software.ulpgc.katas.infrastructure.adapters;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
