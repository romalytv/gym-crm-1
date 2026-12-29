package com.gym.crm.rest;

import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.rest.dto.request.TrainingCreationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trainings")
@Tag(name = "Trainings")
public class TrainingRestController {

    private final GymCrmFacade facade;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Add a training")
    public void addTraining(
            @RequestBody final TrainingCreationRequest request,
            @Parameter(description = "Trainer's HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null
                || isBlank(request.traineeUsername())
                || isBlank(request.trainerUsername())
                || isBlank(request.trainingName())
                || request.trainingDate() == null
                || request.trainingDuration() == null) {
            throw new InvalidInputException("all training fields are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.trainerUsername());
        log.info(
                "REST POST /api/trainings traineeUsername={} trainerUsername={}",
                request.traineeUsername(),
                request.trainerUsername());
        facade.createTraining(
                request.trainerUsername(),
                credentials.password(),
                request.traineeUsername(),
                request.trainingName(),
                request.trainingDate(),
                request.trainingDuration());
    }

    private boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
