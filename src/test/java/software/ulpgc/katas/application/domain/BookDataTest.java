package software.ulpgc.katas.application.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookDataTest {
    @Test
    void valid_data_is_accepted_and_trimmed() {
        BookData data = new BookData("  Dune ", " Frank Herbert ", 1965).validated();
        assertEquals(new BookData("Dune", "Frank Herbert", 1965), data);
    }

    @Test
    void title_is_required() {
        InvalidBookException e = assertThrows(InvalidBookException.class,
                () -> new BookData(" ", "Frank Herbert", 1965).validated());
        assertEquals("The title is required", e.getMessage());
    }

    @Test
    void author_is_required() {
        assertThrows(InvalidBookException.class, () -> new BookData("Dune", null, 1965).validated());
    }

    @Test
    void year_is_required() {
        assertThrows(InvalidBookException.class, () -> new BookData("Dune", "Frank Herbert", null).validated());
    }

    @Test
    void year_must_be_in_range() {
        assertThrows(InvalidBookException.class, () -> new BookData("Dune", "Frank Herbert", 1200).validated());
        assertThrows(InvalidBookException.class, () -> new BookData("Dune", "Frank Herbert", 3000).validated());
    }
}
