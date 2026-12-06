package utilities;

import org.junit.jupiter.api.Test;
import utilities.exception.BlankArgumentException;
import utilities.exception.NullArgumentException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilsTest {

    @Test
    void requireNonBlankValidStrings() {
        assertDoesNotThrow(() -> Validator.requireNonBlank("A", "B", "C"));
    }

    @Test
    void requireNonBlankNullArray() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> Validator.requireNonBlank((String[]) null)
        );

        assertEquals("Argument array must not be null.", ex.getMessage());
    }

    @Test
    void requireNonBlankNullStringThrowsAtCorrectPosition() {
        NullArgumentException ex = assertThrows(
                NullArgumentException.class,
                () -> Validator.requireNonBlank("A", null, "C")
        );

        assertEquals("Argument at position 1 cannot be null.", ex.getMessage());
    }

    @Test
    void requireNonBlankBlankStringThrowsAtCorrectPosition() {
        BlankArgumentException ex = assertThrows(
                BlankArgumentException.class,
                () -> Validator.requireNonBlank("A", "   ", "C")
        );

        assertEquals("String argument at position 1 cannot be blank.", ex.getMessage());
    }

    @Test
    void requireNonNullValidObjects() {
        assertDoesNotThrow(() -> Validator.requireNonNull("A", 1, new Object()));
    }

    @Test
    void requireNonNullNullArray() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> Validator.requireNonNull((Object[]) null)
        );

        assertEquals("Argument array must not be null.", ex.getMessage());
    }

    @Test
    void requireNonNullNullObjectThrowsAtCorrectPosition() {
        NullArgumentException ex = assertThrows(
                NullArgumentException.class,
                () -> Validator.requireNonNull("A", null, "C")
        );

        assertEquals("Argument at position 1 cannot be null.", ex.getMessage());
    }
}
