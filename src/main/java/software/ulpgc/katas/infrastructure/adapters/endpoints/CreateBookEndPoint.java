package software.ulpgc.katas.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.usecases.CreateBookUseCase;
import software.ulpgc.katas.infrastructure.adapters.EndPoint;
import software.ulpgc.katas.infrastructure.adapters.HttpJson;

public class CreateBookEndPoint implements EndPoint {
    private final CreateBookUseCase useCase;
    private final Context context;

    private CreateBookEndPoint(CreateBookUseCase useCase, Context context) {
        this.useCase = useCase;
        this.context = context;
    }

    public static EndPoint use(CreateBookUseCase useCase, Context context) {
        return new CreateBookEndPoint(useCase, context);
    }

    @Override
    public void execute() {
        Book book = useCase.execute(HttpJson.bookDataFrom(context));
        context.header("Location", "/books/" + book.id());
        HttpJson.send(context, 201, book);
    }
}
