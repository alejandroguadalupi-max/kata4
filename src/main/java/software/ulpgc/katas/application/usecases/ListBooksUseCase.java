package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.ports.BookRepository;

import java.util.List;
import java.util.Locale;

public class ListBooksUseCase {
    private final BookRepository repository;

    public ListBooksUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> execute(String author) {
        if (author == null || author.isBlank()) return repository.findAll();
        String wanted = author.strip().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(book -> book.author().toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
    }
}
