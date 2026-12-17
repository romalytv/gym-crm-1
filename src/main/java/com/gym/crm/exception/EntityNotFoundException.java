package com.gym.crm.exception;

import com.gym.crm.exception.GymCrmException;

public class EntityNotFoundException extends GymCrmException {

    public EntityNotFoundException(final String entity, final Long id) {
        super("%s with id %s not found".formatted(entity, id));
    }

    public EntityNotFoundException(final String entity, final String field, final String value) {
        super("%s with %s '%s' not found".formatted(entity, field, value));
    }
}
