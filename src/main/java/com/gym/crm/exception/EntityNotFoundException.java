package com.gym.crm.exception;

import com.gym.crm.exception.GymCrmException;

public class EntityNotFoundException extends GymCrmException {

    public EntityNotFoundException(String entity, Long id) {
        super(entity + " with id " + id + " not found");
    }
}
