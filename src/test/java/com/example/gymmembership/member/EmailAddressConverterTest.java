package com.example.gymmembership.member;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailAddressConverterTest {

    private final EmailAddressConverter converter = new EmailAddressConverter();

    @Test
    void convertsToDatabaseText() {
        String value = converter.convertToDatabaseColumn(new EmailAddress(" ANNA@EXAMPLE.COM "));
        assertThat(value).isEqualTo("anna@example.com");
    }

    @Test
    void convertsToEmailAddress() {
        EmailAddress email = converter.convertToEntityAttribute("anna@example.com");
        assertThat(email.value()).isEqualTo("anna@example.com");
    }
}
