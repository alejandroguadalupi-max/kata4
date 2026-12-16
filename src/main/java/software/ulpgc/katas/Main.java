package software.ulpgc.katas;

import software.ulpgc.katas.infrastructure.BookService;
import software.ulpgc.katas.infrastructure.adapters.InMemoryBookRepository;

public class Main {
    private static final int DEFAULT_PORT = 8081;

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new BookService(InMemoryBookRepository.withSampleBooks()).start(port);
    }
}
