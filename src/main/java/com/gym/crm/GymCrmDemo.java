package com.gym.crm;

import com.gym.crm.exception.AuthenticationException;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.TrainingType;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class GymCrmDemo {

    private final GymCrmFacade facade;

    public void run() {
        final var trainee = facade.createTrainee("John", "Smith", LocalDate.of(2000, 1, 1), "Kyiv");
        final var traineeUsername = trainee.getUser().getUsername();
        final var traineePassword = trainee.getUser().getInitialPassword();

        final var trainer = facade.createTrainer("Anna", "Brown", new TrainingType(null, "Fitness"));
        final var trainerUsername = trainer.getUser().getUsername();
        final var trainerPassword = trainer.getUser().getInitialPassword();

        facade.updateTraineeProfile(traineeUsername, traineePassword, "John", "Smith", trainee.getDateOfBirth(), "Lviv");
        facade.updateTrainerProfile(trainerUsername, trainerPassword, "Anna", "Brown", new TrainingType(null, "Pilates"));

        final var training = facade.createTraining(
                trainerUsername,
                trainerPassword,
                trainee.getId(),
                trainer.getId(),
                "Evening workout",
                new TrainingType(null, "Fitness"),
                LocalDate.now(),
                45);
        log.info("Created training id={}", training.getId());

        facade.deleteTrainee(traineeUsername, traineePassword);
        try {
            facade.getTrainee(traineeUsername, traineePassword);
        } catch (final AuthenticationException e) {
            log.info("Expected: {}", e.getMessage());
        }
    }
}
