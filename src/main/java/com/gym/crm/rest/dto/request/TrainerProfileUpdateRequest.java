package com.gym.crm.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TrainerProfileUpdateRequest(
        String username,
        String firstName,
        String lastName,
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) String specialization,
        Boolean isActive) {
}
