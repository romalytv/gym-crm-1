package com.gym.crm.rest.dto.request;

public record ChangeLoginRequest(String username, String oldPassword, String newPassword) {
}
