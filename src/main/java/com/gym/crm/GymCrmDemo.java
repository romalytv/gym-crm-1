package com.gym.crm;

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
        // data
        log.info("Preloaded trainees: {}", facade.getAllTrainees());
        log.info("Preloaded trainers: {}", facade.getAllTrainers());
        log.info("Preloaded trainings: {}", facade.getAllTrainings());

        // trainee: create, get, update
        final var createdTrainee = facade.createTrainee("John", "Smith", LocalDate.of(2000, 1, 1), "Kyiv");
        log.info("New trainee username={} password={}", createdTrainee.getUsername(), createdTrainee.getPassword());
        final var traineeToUpdate = facade.getTrainee(createdTrainee.getUserId());
        traineeToUpdate.setAddress("Lviv");
        final var trainee = facade.updateTrainee(traineeToUpdate);
        log.info("Updated trainee: {}", facade.getTrainee(trainee.getUserId()));

        // trainer: create, get, update
        final var createdTrainer = facade.createTrainer("Anna", "Brown", new TrainingType("Fitness"));
        log.info("New trainer username={}", createdTrainer.getUsername());
        final var trainerToUpdate = facade.getTrainer(createdTrainer.getUserId());
        trainerToUpdate.setSpecialization(new TrainingType("Pilates"));
        final var trainer = facade.updateTrainer(trainerToUpdate);
        log.info("Updated trainer: {}", facade.getTrainer(trainer.getUserId()));

        // training: create, get
        final var training = facade.createTraining(trainee.getUserId(), trainer.getUserId(),"Evening workout", new TrainingType("Fitness"), LocalDate.now(), 45);
        log.info("Selected training: {}", facade.getTraining(training.getId()));
        log.info("All trainings: {}", facade.getAllTrainings());

        // trainee: delete, then show that a missing trainee is reported with an exception
        facade.deleteTrainee(trainee.getUserId());
        log.info("Trainees after delete: {}", facade.getAllTrainees());
        try {
            facade.getTrainee(trainee.getUserId());
        } catch (final EntityNotFoundException e) {
            log.info("Expected: {}", e.getMessage());
        }
    }
}
