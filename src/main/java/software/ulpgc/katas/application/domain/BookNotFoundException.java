package software.ulpgc.katas.application.domain;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(int id) {
        super("There is no book with id " + id);
    }
}
