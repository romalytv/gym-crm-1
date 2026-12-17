package com.gym.crm.service;

import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.service.InputValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @Test
    void requireTextReturnsValueOrThrows() {
        assertEquals("John", validator.requireText("John", "firstName"));
        assertThrows(InvalidInputException.class, () -> validator.requireText(null, "firstName"));
        assertThrows(InvalidInputException.class, () -> validator.requireText("  ", "firstName"));
    }

    @Test
    void requirePositiveReturnsValueOrThrows() {
        assertEquals(5L, validator.requirePositive(5, "duration"));
        assertThrows(InvalidInputException.class, () -> validator.requirePositive(0, "duration"));
        assertThrows(InvalidInputException.class, () -> validator.requirePositive(-1, "duration"));
    }

    @Test
    void requireIdReturnsIdOrThrows() {
        final var trainee = new Trainee();
        trainee.setUserId(7L);
        assertEquals(7L, validator.requireId(trainee, Trainee::getUserId, "Trainee"));
        assertThrows(InvalidInputException.class, () -> validator.requireId(new Trainee(), Trainee::getUserId, "Trainee"));
        assertThrows(InvalidInputException.class, () -> validator.requireId(null, Trainee::getUserId, "Trainee"));
    }
}
