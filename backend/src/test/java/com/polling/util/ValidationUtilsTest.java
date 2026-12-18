package com.polling.util;

import com.polling.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilsTest {

    @Test
    void sanitizePollQuestionTrimsAndValidatesLength() {
        assertEquals("Favorite stack?", ValidationUtils.sanitizePollQuestion("  Favorite stack?  "));
        assertThrows(BadRequestException.class, () -> ValidationUtils.sanitizePollQuestion("  abc "));
        assertThrows(BadRequestException.class, () -> ValidationUtils.sanitizePollQuestion("   "));
    }

    @Test
    void sanitizePollDescriptionReturnsNullWhenBlank() {
        assertNull(ValidationUtils.sanitizePollDescription("   "));
        assertNull(ValidationUtils.sanitizePollDescription(null));
        assertEquals("Pick one option", ValidationUtils.sanitizePollDescription("  Pick one option  "));
    }

    @Test
    void sanitizePollOptionsRejectsDuplicatesAndBlanks() {
        List<String> sanitized = ValidationUtils.sanitizePollOptions(Arrays.asList(" Java ", "Python", "Go "));
        assertEquals(List.of("Java", "Python", "Go"), sanitized);

        assertThrows(BadRequestException.class, () ->
                ValidationUtils.sanitizePollOptions(List.of("Java", "java")));
        assertThrows(BadRequestException.class, () ->
                ValidationUtils.sanitizePollOptions(List.of("Only One")));
        assertThrows(BadRequestException.class, () ->
                ValidationUtils.sanitizePollOptions(List.of("Valid", "   ")));
    }

    @Test
    void normalizeEmailAndRounding() {
        assertEquals("user@example.com", ValidationUtils.normalizeEmail("  User@Example.COM "));
        assertEquals(33.3, ValidationUtils.roundOneDecimal(100.0 / 3.0));
    }
}
