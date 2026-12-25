package com.musanid.helpdesk.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Input-validation tests for the request DTOs. Owner: Maher Al-Otaibi. */
class ValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static Set<String> invalidFields(Object o) {
        Set<ConstraintViolation<Object>> v = validator.validate(o);
        return v.stream().map(c -> c.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void validTicketPasses() {
        var t = new TicketRequest("Printer not working", "The printer on floor 2 shows offline", "B1-204", 3);
        assertThat(invalidFields(t)).isEmpty();
    }

    @Test
    void shortTitleIsRejected() {
        var t = new TicketRequest("Hi", "The printer on floor 2 shows offline", null, 1);
        assertThat(invalidFields(t)).containsExactly("title");
    }

    @Test
    void emptyDescriptionIsRejected() {
        var t = new TicketRequest("Printer not working", "   ", null, 1);
        assertThat(invalidFields(t)).contains("description");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3, 5001})
    void affectedUsersOutOfRangeIsRejected(int value) {
        var t = new TicketRequest("Printer not working", "The printer on floor 2 shows offline", null, value);
        assertThat(invalidFields(t)).containsExactly("affectedUsers");
    }

    @Test
    void weakPasswordIsRejected() {
        var r = new RegisterRequest("Sara Ali", "sara@example.com", "password", "IT");
        assertThat(invalidFields(r)).containsExactly("password");
    }

    @Test
    void badEmailIsRejected() {
        var r = new RegisterRequest("Sara Ali", "sara-at-example", "Passw0rd1", "IT");
        assertThat(invalidFields(r)).containsExactly("email");
    }

    @Test
    void validRegistrationPasses() {
        var r = new RegisterRequest("Sara Ali", "sara@example.com", "Passw0rd1", "IT");
        assertThat(invalidFields(r)).isEmpty();
    }
}
