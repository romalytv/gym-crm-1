package com.gym.crm.exception;

import com.gym.crm.exception.GymCrmException;

public class InvalidInputException extends GymCrmException {

    public InvalidInputException(final String message) {
        super(message);
    }
}
