package software.ulpgc.katas.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.katas.application.usecases.GetBookUseCase;
import software.ulpgc.katas.infrastructure.adapters.EndPoint;
import software.ulpgc.katas.infrastructure.adapters.HttpJson;

public class GetBookEndPoint implements EndPoint {
    private final GetBookUseCase useCase;
    private final Context context;

    private GetBookEndPoint(GetBookUseCase useCase, Context context) {
        this.useCase = useCase;
        this.context = context;
    }

    public static EndPoint use(GetBookUseCase useCase, Context context) {
        return new GetBookEndPoint(useCase, context);
    }

    @Override
    public void execute() {
        HttpJson.send(context, 200, useCase.execute(HttpJson.idFrom(context)));
    }
}
