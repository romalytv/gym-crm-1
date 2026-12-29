package com.gym.crm.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record TrainingCreationRequest(
        String traineeUsername,
        String trainerUsername,
        String trainingName,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") LocalDate trainingDate,
        Integer trainingDuration) {
}
