package software.ulpgc.katas.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.domain.BookData;
import software.ulpgc.katas.infrastructure.adapters.InMemoryBookRepository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        InMemoryBookRepository repository = new InMemoryBookRepository();
        repository.add(new BookData("Dune", "Frank Herbert", 1965));
        repository.add(new BookData("Neuromancer", "William Gibson", 1984));
        server = new BookService(repository).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .method(method, publisher)
                .header("Content-Type", "application/json")
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void get_books_returns_the_list_as_json() throws Exception {
        HttpResponse<String> response = send("GET", "/books", null);
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        assertEquals("[{\"id\":1,\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"year\":1965},"
                + "{\"id\":2,\"title\":\"Neuromancer\",\"author\":\"William Gibson\",\"year\":1984}]", response.body());
    }

    @Test
    void get_books_can_filter_by_author() throws Exception {
        HttpResponse<String> response = send("GET", "/books?author=gibson", null);
        assertEquals(200, response.statusCode());
        assertEquals("[{\"id\":2,\"title\":\"Neuromancer\",\"author\":\"William Gibson\",\"year\":1984}]", response.body());
    }

    @Test
    void get_one_book() throws Exception {
        HttpResponse<String> response = send("GET", "/books/1", null);
        assertEquals(200, response.statusCode());
        assertEquals("{\"id\":1,\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"year\":1965}", response.body());
    }

    @Test
    void missing_book_gives_404() throws Exception {
        HttpResponse<String> response = send("GET", "/books/99", null);
        assertEquals(404, response.statusCode());
        assertEquals("{\"error\":\"No existe ningún libro con id 99\"}", response.body());
    }

    @Test
    void id_that_is_not_a_number_gives_400() throws Exception {
        HttpResponse<String> response = send("GET", "/books/abc", null);
        assertEquals(400, response.statusCode());
        assertEquals("{\"error\":\"El id del libro debe ser un número entero: abc\"}", response.body());
    }

    @Test
    void post_creates_a_book_and_it_can_be_read_afterwards() throws Exception {
        HttpResponse<String> created = send("POST", "/books", "{\"title\":\"Hyperion\",\"author\":\"Dan Simmons\",\"year\":1989}");
        assertEquals(201, created.statusCode());
        assertEquals("/books/3", created.headers().firstValue("Location").orElse(""));
        assertEquals("{\"id\":3,\"title\":\"Hyperion\",\"author\":\"Dan Simmons\",\"year\":1989}", created.body());

        HttpResponse<String> read = send("GET", "/books/3", null);
        assertEquals(200, read.statusCode());
        assertEquals(created.body(), read.body());
    }

    @Test
    void post_with_invalid_data_gives_400_with_the_reason() throws Exception {
        HttpResponse<String> response = send("POST", "/books", "{\"title\":\"\",\"author\":\"Dan Simmons\",\"year\":1989}");
        assertEquals(400, response.statusCode());
        assertEquals("{\"error\":\"El título es obligatorio\"}", response.body());
        assertEquals(2, send("GET", "/books", null).body().split("\"id\"").length - 1);
    }

    @Test
    void post_with_broken_json_gives_400() throws Exception {
        HttpResponse<String> response = send("POST", "/books", "{\"title\": ");
        assertEquals(400, response.statusCode());
        assertEquals("{\"error\":\"El cuerpo de la petición no es un JSON válido\"}", response.body());
    }

    @Test
    void put_replaces_an_existing_book() throws Exception {
        HttpResponse<String> response = send("PUT", "/books/1", "{\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"year\":1966}");
        assertEquals(200, response.statusCode());
        assertEquals("{\"id\":1,\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"year\":1966}", send("GET", "/books/1", null).body());
    }

    @Test
    void put_on_a_missing_book_gives_404() throws Exception {
        HttpResponse<String> response = send("PUT", "/books/99", "{\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"year\":1966}");
        assertEquals(404, response.statusCode());
    }
}
