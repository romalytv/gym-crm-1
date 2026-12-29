package com.gym.crm.rest;

import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.rest.dto.request.ActivationRequest;
import com.gym.crm.rest.dto.request.TrainerProfileUpdateRequest;
import com.gym.crm.rest.dto.request.TrainerRegistrationRequest;
import com.gym.crm.rest.dto.response.CredentialsResponse;
import com.gym.crm.rest.dto.response.TraineeSummaryResponse;
import com.gym.crm.rest.dto.response.TrainerProfileResponse;
import com.gym.crm.rest.dto.response.TrainerProfileUpdateResponse;
import com.gym.crm.rest.dto.response.TrainerTrainingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trainers")
@Tag(name = "Trainers")
public class TrainerRestController {

    private final GymCrmFacade facade;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Register a trainer")
    public CredentialsResponse register(@RequestBody final TrainerRegistrationRequest request) {
        if (request == null) {
            throw new InvalidInputException("request body must not be null");
        }
        log.info("REST POST /api/trainers registration requested");
        final var trainer = facade.createTrainer(
                request.firstName(), request.lastName(), new TrainingType(request.specialization()));
        return new CredentialsResponse(trainer.getUser().getUsername(), trainer.getUser().getInitialPassword());
    }

    @GetMapping("/profile")
    @Operation(summary = "Get a trainer profile")
    public TrainerProfileResponse getProfile(
            @Parameter(required = true) @RequestParam final String username,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST GET /api/trainers/profile username={}", username);
        return toProfile(facade.getTrainer(username, credentials.password()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update a trainer profile")
    public TrainerProfileUpdateResponse updateProfile(
            @RequestBody final TrainerProfileUpdateRequest request,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null || request.isActive() == null) {
            throw new InvalidInputException("request body and isActive are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.username());
        log.info("REST PUT /api/trainers/profile username={}", request.username());
        final var trainer = facade.updateTrainerProfile(
                request.username(),
                credentials.password(),
                request.firstName(),
                request.lastName(),
                request.isActive());
        return new TrainerProfileUpdateResponse(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getTrainingTypeName(),
                trainer.getUser().isActive(),
                traineeSummaries(trainer.getTrainees()));
    }

    @GetMapping("/trainings")
    @Operation(summary = "Get a trainer's training history")
    public List<TrainerTrainingResponse> getTrainings(
            @Parameter(required = true) @RequestParam final String username,
            @RequestParam(required = false) final LocalDate periodFrom,
            @RequestParam(required = false) final LocalDate periodTo,
            @RequestParam(required = false) final String traineeName,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST GET /api/trainers/trainings username={}", username);
        return facade.getTrainerTrainings(
                        username, credentials.password(), periodFrom, periodTo, traineeName).stream()
                .map(TrainerRestController::toTrainerTraining)
                .toList();
    }

    @PatchMapping("/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate a trainer")
    public void setActivation(
            @RequestBody final ActivationRequest request,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null || request.isActive() == null) {
            throw new InvalidInputException("request body and isActive are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.username());
        log.info("REST PATCH /api/trainers/activation username={} active={}", request.username(), request.isActive());
        if (request.isActive()) {
            facade.activateTrainer(request.username(), credentials.password());
        } else {
            facade.deactivateTrainer(request.username(), credentials.password());
        }
    }

    private static TrainerProfileResponse toProfile(final Trainer trainer) {
        return new TrainerProfileResponse(
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getTrainingTypeName(),
                trainer.getUser().isActive(),
                traineeSummaries(trainer.getTrainees()));
    }

    private static List<TraineeSummaryResponse> traineeSummaries(final Iterable<Trainee> trainees) {
        final var summaries = new ArrayList<TraineeSummaryResponse>();
        trainees.forEach(trainee -> summaries.add(new TraineeSummaryResponse(
                trainee.getUser().getUsername(),
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName())));
        return List.copyOf(summaries);
    }

    private static TrainerTrainingResponse toTrainerTraining(final Training training) {
        return new TrainerTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType().getTrainingTypeName(),
                training.getTrainingDuration(),
                "%s %s".formatted(
                        training.getTrainee().getUser().getFirstName(),
                        training.getTrainee().getUser().getLastName()));
    }
}
