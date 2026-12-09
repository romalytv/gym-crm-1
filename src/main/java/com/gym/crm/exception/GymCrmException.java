package com.gym.crm.exception;

public class GymCrmException extends RuntimeException {

    public GymCrmException(final String message) {
        super(message);
    }

    public GymCrmException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
