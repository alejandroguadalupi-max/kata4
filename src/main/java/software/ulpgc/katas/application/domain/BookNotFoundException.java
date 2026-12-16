package software.ulpgc.katas.application.domain;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(int id) {
        super("No existe ningún libro con id " + id);
    }
}
