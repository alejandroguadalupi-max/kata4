package software.ulpgc.katas.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.katas.application.usecases.ReplaceBookUseCase;
import software.ulpgc.katas.infrastructure.adapters.EndPoint;
import software.ulpgc.katas.infrastructure.adapters.HttpJson;

public class ReplaceBookEndPoint implements EndPoint {
    private final ReplaceBookUseCase useCase;
    private final Context context;

    private ReplaceBookEndPoint(ReplaceBookUseCase useCase, Context context) {
        this.useCase = useCase;
        this.context = context;
    }

    public static EndPoint use(ReplaceBookUseCase useCase, Context context) {
        return new ReplaceBookEndPoint(useCase, context);
    }

    @Override
    public void execute() {
        int id = HttpJson.idFrom(context);
        HttpJson.send(context, 200, useCase.execute(id, HttpJson.bookDataFrom(context)));
    }
}
