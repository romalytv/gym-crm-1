package com.gym.crm.rest.dto.response;

public record TrainerSummaryResponse(
        String username,
        String firstName,
        String lastName,
        String specialization) {
}
