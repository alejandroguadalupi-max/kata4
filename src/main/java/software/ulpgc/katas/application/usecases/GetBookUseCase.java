package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookNotFoundException;
import software.ulpgc.katas.application.ports.BookRepository;

public class GetBookUseCase {
    private final BookRepository repository;

    public GetBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public Book execute(int id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
