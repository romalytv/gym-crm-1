package com.gym.crm.rest;

import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.rest.dto.request.ActivationRequest;
import com.gym.crm.rest.dto.request.TraineeProfileUpdateRequest;
import com.gym.crm.rest.dto.request.TraineeRegistrationRequest;
import com.gym.crm.rest.dto.request.TrainerUsernameRequest;
import com.gym.crm.rest.dto.request.UpdateTraineeTrainersRequest;
import com.gym.crm.rest.dto.response.CredentialsResponse;
import com.gym.crm.rest.dto.response.TraineeProfileResponse;
import com.gym.crm.rest.dto.response.TraineeProfileUpdateResponse;
import com.gym.crm.rest.dto.response.TraineeTrainingResponse;
import com.gym.crm.rest.dto.response.TrainerSummaryResponse;
import com.gym.crm.rest.dto.response.UpdateTraineeTrainersResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/trainees")
@Tag(name = "Trainees")
public class TraineeRestController {

    private final GymCrmFacade facade;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Register a trainee")
    public CredentialsResponse register(@RequestBody final TraineeRegistrationRequest request) {
        if (request == null) {
            throw new InvalidInputException("request body must not be null");
        }
        log.info("REST POST /api/trainees registration requested");
        final var trainee = facade.createTrainee(
                request.firstName(), request.lastName(), request.dateOfBirth(), request.address());
        return new CredentialsResponse(trainee.getUser().getUsername(), trainee.getUser().getInitialPassword());
    }

    @GetMapping("/profile")
    @Operation(summary = "Get a trainee profile")
    public TraineeProfileResponse getProfile(
            @Parameter(required = true) @RequestParam final String username,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST GET /api/trainees/profile username={}", username);
        return toProfile(facade.getTrainee(username, credentials.password()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update a trainee profile")
    public TraineeProfileUpdateResponse updateProfile(
            @RequestBody final TraineeProfileUpdateRequest request,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null || request.isActive() == null) {
            throw new InvalidInputException("request body and isActive are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.username());
        log.info("REST PUT /api/trainees/profile username={}", request.username());
        final var trainee = facade.updateTraineeProfile(
                request.username(),
                credentials.password(),
                request.firstName(),
                request.lastName(),
                request.dateOfBirth(),
                request.address(),
                request.isActive());
        return new TraineeProfileUpdateResponse(
                trainee.getUser().getUsername(),
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().isActive(),
                trainerSummaries(trainee.getTrainers()));
    }

    @DeleteMapping("/profile")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete a trainee profile")
    public void deleteProfile(
            @Parameter(required = true) @RequestParam final String username,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST DELETE /api/trainees/profile username={}", username);
        facade.deleteTrainee(username, credentials.password());
    }

    @GetMapping("/not-assigned-trainers")
    @Operation(summary = "Get active trainers not assigned to a trainee")
    public List<TrainerSummaryResponse> getNotAssignedTrainers(
            @Parameter(required = true) @RequestParam final String username,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST GET /api/trainees/not-assigned-trainers username={}", username);
        return facade.getNotAssignedTrainers(username, credentials.password()).stream()
                .map(TraineeRestController::trainerSummary)
                .toList();
    }

    @PutMapping("/trainers")
    @Operation(summary = "Replace the trainers assigned to a trainee")
    public UpdateTraineeTrainersResponse updateTrainers(
            @RequestBody final UpdateTraineeTrainersRequest request,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null || request.trainers() == null) {
            throw new InvalidInputException("request body and trainers are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.username());
        log.info("REST PUT /api/trainees/trainers username={}", request.username());
        final var trainerUsernames = request.trainers().stream()
                .map(this::requireTrainerUsername)
                .toList();
        final var updated = facade.updateTraineeTrainers(request.username(), credentials.password(), trainerUsernames);
        return new UpdateTraineeTrainersResponse(trainerSummaries(updated.getTrainers()));
    }

    @GetMapping("/trainings")
    @Operation(summary = "Get a trainee's training history")
    public List<TraineeTrainingResponse> getTrainings(
            @Parameter(required = true) @RequestParam final String username,
            @RequestParam(required = false) final LocalDate periodFrom,
            @RequestParam(required = false) final LocalDate periodTo,
            @RequestParam(required = false) final String trainerName,
            @RequestParam(required = false) final String trainingType,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(username);
        log.info("REST GET /api/trainees/trainings username={}", username);
        return facade.getTraineeTrainings(
                        username, credentials.password(), periodFrom, periodTo, trainerName, trainingType).stream()
                .map(TraineeRestController::toTraineeTraining)
                .toList();
    }

    @PatchMapping("/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate a trainee")
    public void setActivation(
            @RequestBody final ActivationRequest request,
            @Parameter(description = "HTTP Basic credentials")
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) final String authorization) {
        if (request == null || request.isActive() == null) {
            throw new InvalidInputException("request body and isActive are required");
        }
        final var credentials = BasicAuthCredentials.fromAuthorizationHeader(authorization);
        credentials.requireUsername(request.username());
        log.info("REST PATCH /api/trainees/activation username={} active={}", request.username(), request.isActive());
        if (request.isActive()) {
            facade.activateTrainee(request.username(), credentials.password());
        } else {
            facade.deactivateTrainee(request.username(), credentials.password());
        }
    }

    private static TraineeProfileResponse toProfile(final Trainee trainee) {
        return new TraineeProfileResponse(
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().isActive(),
                trainerSummaries(trainee.getTrainers()));
    }

    private static List<TrainerSummaryResponse> trainerSummaries(final Iterable<Trainer> trainers) {
        final var summaries = new ArrayList<TrainerSummaryResponse>();
        trainers.forEach(trainer -> summaries.add(trainerSummary(trainer)));
        return List.copyOf(summaries);
    }

    private static TrainerSummaryResponse trainerSummary(final Trainer trainer) {
        return new TrainerSummaryResponse(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getTrainingTypeName());
    }

    private String requireTrainerUsername(final TrainerUsernameRequest request) {
        if (request == null) {
            throw new InvalidInputException("trainer entry must not be null");
        }
        return request.username();
    }

    private static TraineeTrainingResponse toTraineeTraining(final Training training) {
        return new TraineeTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType().getTrainingTypeName(),
                training.getTrainingDuration(),
                "%s %s".formatted(
                        training.getTrainer().getUser().getFirstName(),
                        training.getTrainer().getUser().getLastName()));
    }
}
