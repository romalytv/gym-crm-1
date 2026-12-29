package com.gym.crm.rest.dto.response;

public record ApiError(int status, String error, String message) {
}
