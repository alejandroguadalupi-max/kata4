package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookData;
import software.ulpgc.katas.application.ports.BookRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryBookRepository implements BookRepository {
    private final Map<Integer, Book> books = new TreeMap<>();
    private int nextId = 1;

    public static InMemoryBookRepository withSampleBooks() {
        InMemoryBookRepository repository = new InMemoryBookRepository();
        repository.add(new BookData("Cien años de soledad", "Gabriel García Márquez", 1967));
        repository.add(new BookData("El Quijote", "Miguel de Cervantes", 1605));
        repository.add(new BookData("La sombra del viento", "Carlos Ruiz Zafón", 2001));
        return repository;
    }

    @Override
    public synchronized List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    @Override
    public synchronized Optional<Book> findById(int id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public synchronized Book add(BookData data) {
        Book book = data.withId(nextId++);
        books.put(book.id(), book);
        return book;
    }

    @Override
    public synchronized Optional<Book> replace(int id, BookData data) {
        if (!books.containsKey(id)) return Optional.empty();
        Book book = data.withId(id);
        books.put(id, book);
        return Optional.of(book);
    }
}
