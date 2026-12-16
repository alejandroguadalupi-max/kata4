package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookData;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();

    Optional<Book> findById(int id);

    Book add(BookData data);

    Optional<Book> replace(int id, BookData data);
}
