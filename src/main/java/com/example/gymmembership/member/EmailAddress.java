package com.example.gymmembership.member;

import java.util.Locale;
import java.util.regex.Pattern;

public record EmailAddress(String value) {

    private static final Pattern SIMPLE_EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public EmailAddress {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email address is required");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!SIMPLE_EMAIL.matcher(value).matches()) {
            throw new IllegalArgumentException("Email address is invalid");
        }
    }
}
