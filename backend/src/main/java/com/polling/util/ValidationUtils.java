package com.polling.util;

import com.polling.exception.BadRequestException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Shared normalization and validation helpers for user input and poll options.
 */
public final class ValidationUtils {

    private static final int MIN_QUESTION_LENGTH = 5;
    private static final int MAX_QUESTION_LENGTH = 300;
    private static final int MAX_DESCRIPTION_LENGTH = 600;
    private static final int MIN_OPTIONS = 2;
    private static final int MAX_OPTIONS = 15;
    private static final int MAX_OPTION_LENGTH = 150;

    private ValidationUtils() {
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Trims and validates a poll question against length boundaries.
     */
    public static String sanitizePollQuestion(String rawQuestion) {
        String question = normalizeText(rawQuestion);
        if (question.length() < MIN_QUESTION_LENGTH || question.length() > MAX_QUESTION_LENGTH) {
            throw new BadRequestException(
                    "Poll question must be between " + MIN_QUESTION_LENGTH + " and " + MAX_QUESTION_LENGTH + " characters"
            );
        }
        return question;
    }

    /**
     * Trims and validates an optional poll description, returning {@code null} when blank.
     */
    public static String sanitizePollDescription(String rawDescription) {
        String description = normalizeText(rawDescription);
        if (description.isEmpty()) {
            return null;
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new BadRequestException("Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        return description;
    }

    /**
     * Validates and normalizes poll options, rejecting blank entries, duplicates, or out-of-range counts.
     */
    public static List<String> sanitizePollOptions(List<String> rawOptions) {
        if (rawOptions == null || rawOptions.isEmpty()) {
            throw new BadRequestException("At least two poll options are required");
        }

        List<String> cleaned = new ArrayList<>();
        Set<String> seenLower = new LinkedHashSet<>();

        for (String raw : rawOptions) {
            String trimmed = normalizeText(raw);
            if (trimmed.isEmpty()) {
                throw new BadRequestException("Poll options must not be blank");
            }
            if (trimmed.length() > MAX_OPTION_LENGTH) {
                throw new BadRequestException("Each poll option must not exceed " + MAX_OPTION_LENGTH + " characters");
            }
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (!seenLower.add(key)) {
                throw new BadRequestException("Duplicate poll option detected: '" + trimmed + "'");
            }
            cleaned.add(trimmed);
        }

        if (cleaned.size() < MIN_OPTIONS || cleaned.size() > MAX_OPTIONS) {
            throw new BadRequestException(
                    "A poll must have between " + MIN_OPTIONS + " and " + MAX_OPTIONS + " unique options"
            );
        }

        return cleaned;
    }

    public static double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
