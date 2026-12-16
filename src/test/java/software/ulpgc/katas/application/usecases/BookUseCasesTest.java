package software.ulpgc.katas.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.BookData;
import software.ulpgc.katas.application.domain.BookNotFoundException;
import software.ulpgc.katas.application.domain.InvalidBookException;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.infrastructure.adapters.InMemoryBookRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookUseCasesTest {
    private BookRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookRepository();
        repository.add(new BookData("Dune", "Frank Herbert", 1965));
        repository.add(new BookData("Children of Dune", "Frank Herbert", 1976));
        repository.add(new BookData("Neuromancer", "William Gibson", 1984));
    }

    @Test
    void lists_all_books_without_filter() {
        assertEquals(3, new ListBooksUseCase(repository).execute(null).size());
    }

    @Test
    void filters_books_by_author_ignoring_case() {
        List<Book> books = new ListBooksUseCase(repository).execute("herbert");
        assertEquals(List.of("Dune", "Children of Dune"), books.stream().map(Book::title).toList());
    }

    @Test
    void gets_an_existing_book() {
        assertEquals(new Book(3, "Neuromancer", "William Gibson", 1984), new GetBookUseCase(repository).execute(3));
    }

    @Test
    void missing_book_is_not_found() {
        assertThrows(BookNotFoundException.class, () -> new GetBookUseCase(repository).execute(99));
    }

    @Test
    void creates_a_book_with_the_next_id() {
        Book book = new CreateBookUseCase(repository).execute(new BookData("Hyperion", "Dan Simmons", 1989));
        assertEquals(new Book(4, "Hyperion", "Dan Simmons", 1989), book);
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void invalid_book_is_not_created() {
        assertThrows(InvalidBookException.class,
                () -> new CreateBookUseCase(repository).execute(new BookData("", "Dan Simmons", 1989)));
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void replaces_an_existing_book() {
        new ReplaceBookUseCase(repository).execute(1, new BookData("Dune", "Frank Herbert", 1966));
        assertEquals(1966, repository.findById(1).orElseThrow().year());
    }

    @Test
    void replacing_a_missing_book_is_not_found() {
        assertThrows(BookNotFoundException.class,
                () -> new ReplaceBookUseCase(repository).execute(99, new BookData("Dune", "Frank Herbert", 1965)));
    }
}
