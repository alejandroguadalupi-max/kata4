package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookData;
import software.ulpgc.katas.application.domain.BookNotFoundException;
import software.ulpgc.katas.application.ports.BookRepository;

public class ReplaceBookUseCase {
    private final BookRepository repository;

    public ReplaceBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public Book execute(int id, BookData data) {
        BookData valid = data.validated();
        return repository.replace(id, valid).orElseThrow(() -> new BookNotFoundException(id));
    }
}
