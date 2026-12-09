package com.gym.crm.service;

import com.gym.crm.exception.InvalidInputException;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.stereotype.Component;

/** Argument-validation bean shared by the services. */
@Component
public class InputValidator {

    public String requireText(final String value, final String field) {
        return Optional.ofNullable(value)
                .filter(text -> !text.isBlank())
                .orElseThrow(() -> new InvalidInputException("%s must not be blank".formatted(field)));
    }

    public long requirePositive(final long value, final String field) {
        return Optional.of(value)
                .filter(number -> number > 0)
                .orElseThrow(() -> new InvalidInputException("%s must be positive".formatted(field)));
    }

    public <T> Long requireId(final T entity, final Function<T, Long> idOf, final String name) {
        return Optional.ofNullable(entity)
                .map(idOf)
                .orElseThrow(() -> new InvalidInputException("%s with id is required".formatted(name)));
    }
}
