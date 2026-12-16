package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.javalin.http.Context;
import software.ulpgc.katas.application.domain.BookData;

import java.util.Map;

public class HttpJson {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    public static void send(Context context, int status, Object body) {
        context.status(status).contentType("application/json").result(GSON.toJson(body));
    }

    public static void sendError(Context context, int status, String message) {
        send(context, status, Map.of("error", message));
    }

    public static BookData bookDataFrom(Context context) {
        try {
            BookData data = GSON.fromJson(context.body(), BookData.class);
            if (data == null) throw new BadRequestException("El cuerpo de la petición está vacío");
            return data;
        } catch (JsonParseException e) {
            throw new BadRequestException("El cuerpo de la petición no es un JSON válido");
        }
    }

    public static int idFrom(Context context) {
        String id = context.pathParam("id");
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            throw new BadRequestException("El id del libro debe ser un número entero: " + id);
        }
    }
}
