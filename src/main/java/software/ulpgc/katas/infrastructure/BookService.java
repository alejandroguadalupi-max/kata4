package software.ulpgc.katas.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.katas.application.domain.BookNotFoundException;
import software.ulpgc.katas.application.domain.InvalidBookException;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.application.usecases.CreateBookUseCase;
import software.ulpgc.katas.application.usecases.GetBookUseCase;
import software.ulpgc.katas.application.usecases.ListBooksUseCase;
import software.ulpgc.katas.application.usecases.ReplaceBookUseCase;
import software.ulpgc.katas.infrastructure.adapters.BadRequestException;
import software.ulpgc.katas.infrastructure.adapters.HttpJson;
import software.ulpgc.katas.infrastructure.adapters.endpoints.CreateBookEndPoint;
import software.ulpgc.katas.infrastructure.adapters.endpoints.GetBookEndPoint;
import software.ulpgc.katas.infrastructure.adapters.endpoints.ListBooksEndPoint;
import software.ulpgc.katas.infrastructure.adapters.endpoints.ReplaceBookEndPoint;

public class BookService {
    private final ListBooksUseCase listBooks;
    private final GetBookUseCase getBook;
    private final CreateBookUseCase createBook;
    private final ReplaceBookUseCase replaceBook;

    public BookService(BookRepository repository) {
        this.listBooks = new ListBooksUseCase(repository);
        this.getBook = new GetBookUseCase(repository);
        this.createBook = new CreateBookUseCase(repository);
        this.replaceBook = new ReplaceBookUseCase(repository);
    }

    public Javalin start(int port) {
        return Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        config.routes.get("/books", context -> ListBooksEndPoint.use(listBooks, context).execute());
        config.routes.get("/books/{id}", context -> GetBookEndPoint.use(getBook, context).execute());
        config.routes.post("/books", context -> CreateBookEndPoint.use(createBook, context).execute());
        config.routes.put("/books/{id}", context -> ReplaceBookEndPoint.use(replaceBook, context).execute());

        config.routes.exception(BadRequestException.class, (e, context) -> HttpJson.sendError(context, 400, e.getMessage()));
        config.routes.exception(InvalidBookException.class, (e, context) -> HttpJson.sendError(context, 400, e.getMessage()));
        config.routes.exception(BookNotFoundException.class, (e, context) -> HttpJson.sendError(context, 404, e.getMessage()));
    }
}
