package com.gym.crm.rest.dto.response;

import java.util.List;

public record TrainerProfileResponse(
        String firstName,
        String lastName,
        String specialization,
        boolean isActive,
        List<TraineeSummaryResponse> trainees) {
}
