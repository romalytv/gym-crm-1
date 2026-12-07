package com.gym.crm.service;

import com.gym.crm.exception.InvalidInputException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Function;

/** Argument-validation bean shared by the services. */
@Component
public class InputValidator {

    public String requireText(final String value, final String field) {
        return Optional.ofNullable(value)
                .filter(text -> !text.isBlank())
                .orElseThrow(() -> new InvalidInputException(field + " must not be blank"));
    }

    public long requirePositive(final long value, final String field) {
        return Optional.of(value)
                .filter(number -> number > 0)
                .orElseThrow(() -> new InvalidInputException(field + " must be positive"));
    }

    public <T> Long requireId(final T entity, final Function<T, Long> idOf, final String name) {
        return Optional.ofNullable(entity)
                .map(idOf)
                .orElseThrow(() -> new InvalidInputException(name + " with id is required"));
    }
}
