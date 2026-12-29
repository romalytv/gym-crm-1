package com.gym.crm.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record TrainerTrainingResponse(
        String trainingName,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") LocalDate trainingDate,
        String trainingType,
        int trainingDuration,
        String traineeName) {
}
