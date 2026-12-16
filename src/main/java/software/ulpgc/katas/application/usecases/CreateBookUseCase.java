package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookData;
import software.ulpgc.katas.application.ports.BookRepository;

public class CreateBookUseCase {
    private final BookRepository repository;

    public CreateBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public Book execute(BookData data) {
        return repository.add(data.validated());
    }
}
