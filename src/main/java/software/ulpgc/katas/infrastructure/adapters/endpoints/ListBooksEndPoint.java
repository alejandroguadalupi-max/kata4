package software.ulpgc.katas.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.katas.application.usecases.ListBooksUseCase;
import software.ulpgc.katas.infrastructure.adapters.EndPoint;
import software.ulpgc.katas.infrastructure.adapters.HttpJson;

public class ListBooksEndPoint implements EndPoint {
    private final ListBooksUseCase useCase;
    private final Context context;

    private ListBooksEndPoint(ListBooksUseCase useCase, Context context) {
        this.useCase = useCase;
        this.context = context;
    }

    public static EndPoint use(ListBooksUseCase useCase, Context context) {
        return new ListBooksEndPoint(useCase, context);
    }

    @Override
    public void execute() {
        HttpJson.send(context, 200, useCase.execute(context.queryParam("author")));
    }
}
