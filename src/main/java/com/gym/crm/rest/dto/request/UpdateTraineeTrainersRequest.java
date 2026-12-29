package com.gym.crm.rest.dto.request;

import java.util.List;

public record UpdateTraineeTrainersRequest(String username, List<TrainerUsernameRequest> trainers) {
}
