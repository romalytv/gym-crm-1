package com.gym.crm.facade;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GymCrmFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public Trainee createTrainee(final String firstName, final String lastName, final LocalDate dateOfBirth, final String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainee updateTrainee(final Trainee trainee) {
        return traineeService.update(trainee);
    }

    public void deleteTrainee(final Long id) {
        traineeService.delete(id);
    }

    public Trainee getTrainee(final Long id) {
        return traineeService.findById(id);
    }

    public List<Trainee> getAllTrainees() {
        return traineeService.findAll();
    }

    public Trainer createTrainer(final String firstName, final String lastName, final TrainingType specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Trainer updateTrainer(final Trainer trainer) {
        return trainerService.update(trainer);
    }

    public Trainer getTrainer(final Long id) {
        return trainerService.findById(id);
    }

    public List<Trainer> getAllTrainers() {
        return trainerService.findAll();
    }

    public Training createTraining(final Long traineeId, final Long trainerId, final String name, final TrainingType type, final LocalDate date, final int duration) {
        return trainingService.create(traineeId, trainerId, name, type, date, duration);
    }

    public Training getTraining(final Long id) {
        return trainingService.findById(id);
    }

    public List<Training> getAllTrainings() {
        return trainingService.findAll();
    }
}
