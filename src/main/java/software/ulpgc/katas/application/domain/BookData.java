package software.ulpgc.katas.application.domain;

import java.time.Year;

public record BookData(String title, String author, Integer year) {
    public static final int FIRST_PRINTED_YEAR = 1450;

    public BookData validated() {
        if (isBlank(title)) throw new InvalidBookException("El título es obligatorio");
        if (isBlank(author)) throw new InvalidBookException("El autor es obligatorio");
        if (year == null) throw new InvalidBookException("El año es obligatorio");
        int lastYear = Year.now().getValue();
        if (year < FIRST_PRINTED_YEAR || year > lastYear) {
            throw new InvalidBookException("El año debe estar entre " + FIRST_PRINTED_YEAR + " y " + lastYear
                    + " (se recibió " + year + ")");
        }
        return new BookData(title.strip(), author.strip(), year);
    }

    public Book withId(int id) {
        return new Book(id, title, author, year);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
