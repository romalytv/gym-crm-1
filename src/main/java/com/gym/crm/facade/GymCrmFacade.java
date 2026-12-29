package com.gym.crm.facade;

import com.gym.crm.exception.AuthenticationException;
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

    public Trainee updateTraineeProfile(
            final String username,
            final String password,
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final String address) {
        requireTraineeAuthentication(username, password);
        return traineeService.updateProfileByUsername(username, firstName, lastName, dateOfBirth, address);
    }

    public Trainee updateTraineeProfile(
            final String username,
            final String password,
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final String address,
            final boolean isActive) {
        requireTraineeAuthentication(username, password);
        return traineeService.updateProfileByUsername(username, firstName, lastName, dateOfBirth, address, isActive);
    }

    public void changeTraineePassword(final String username, final String password, final String newPassword) {
        requireTraineeAuthentication(username, password);
        traineeService.changePassword(username, newPassword);
    }

    public void activateTrainee(final String username, final String password) {
        requireTraineeAuthentication(username, password);
        traineeService.activate(username);
    }

    public void deactivateTrainee(final String username, final String password) {
        requireTraineeAuthentication(username, password);
        traineeService.deactivate(username);
    }

    public void deleteTrainee(final String username, final String password) {
        requireTraineeAuthentication(username, password);
        traineeService.deleteByUsername(username);
    }

    public Trainee getTrainee(final String username, final String password) {
        requireTraineeAuthentication(username, password);
        return traineeService.findByUsername(username);
    }

    public List<Trainer> getNotAssignedTrainers(final String traineeUsername, final String password) {
        requireTraineeAuthentication(traineeUsername, password);
        return traineeService.findNotAssignedTrainers(traineeUsername);
    }

    public Trainee updateTraineeTrainers(
            final String traineeUsername,
            final String password,
            final List<String> trainerUsernames) {
        requireTraineeAuthentication(traineeUsername, password);
        return traineeService.updateTrainers(traineeUsername, trainerUsernames);
    }

    public boolean authenticateTrainee(final String username, final String password) {
        return traineeService.isCredentialsValid(username, password);
    }

    public Trainer createTrainer(final String firstName, final String lastName, final TrainingType specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Trainer updateTrainerProfile(
            final String username,
            final String password,
            final String firstName,
            final String lastName,
            final TrainingType specialization) {
        requireTrainerAuthentication(username, password);
        return trainerService.updateProfileByUsername(username, firstName, lastName, specialization);
    }

    public Trainer updateTrainerProfile(
            final String username,
            final String password,
            final String firstName,
            final String lastName,
            final boolean isActive) {
        requireTrainerAuthentication(username, password);
        return trainerService.updateProfileByUsername(username, firstName, lastName, isActive);
    }

    public void changeTrainerPassword(final String username, final String password, final String newPassword) {
        requireTrainerAuthentication(username, password);
        trainerService.changePassword(username, newPassword);
    }

    public void activateTrainer(final String username, final String password) {
        requireTrainerAuthentication(username, password);
        trainerService.activate(username);
    }

    public void deactivateTrainer(final String username, final String password) {
        requireTrainerAuthentication(username, password);
        trainerService.deactivate(username);
    }

    public Trainer getTrainer(final String username, final String password) {
        requireTrainerAuthentication(username, password);
        return trainerService.findByUsername(username);
    }

    public boolean authenticateTrainer(final String username, final String password) {
        return trainerService.isCredentialsValid(username, password);
    }

    public Training createTraining(
            final String trainerUsername,
            final String password,
            final Long traineeId,
            final Long trainerId,
            final String name,
            final TrainingType type,
            final LocalDate date,
            final int duration) {
        requireTrainerAuthentication(trainerUsername, password);
        return trainingService.create(traineeId, trainerId, name, type, date, duration);
    }

    public Training createTraining(
            final String trainerUsername,
            final String password,
            final String traineeUsername,
            final String name,
            final LocalDate date,
            final int duration) {
        requireTrainerAuthentication(trainerUsername, password);
        return trainingService.create(traineeUsername, trainerUsername, name, date, duration);
    }

    public List<Training> getTraineeTrainings(
            final String traineeUsername,
            final String password,
            final LocalDate fromDate,
            final LocalDate toDate,
            final String trainerName,
            final String trainingTypeName) {
        requireTraineeAuthentication(traineeUsername, password);
        return trainingService.findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, trainingTypeName);
    }

    public List<Training> getTrainerTrainings(
            final String trainerUsername,
            final String password,
            final LocalDate fromDate,
            final LocalDate toDate,
            final String traineeName) {
        requireTrainerAuthentication(trainerUsername, password);
        return trainingService.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName);
    }

    public List<TrainingType> getTrainingTypes(final String username, final String password) {
        if (!traineeService.isCredentialsValid(username, password)
                && !trainerService.isCredentialsValid(username, password)) {
            throw new AuthenticationException("Invalid username or password");
        }
        return trainingService.findAllTrainingTypes();
    }

    private void requireTraineeAuthentication(final String username, final String password) {
        if (!traineeService.isCredentialsValid(username, password)) {
            throw new AuthenticationException("Invalid trainee credentials");
        }
    }

    private void requireTrainerAuthentication(final String username, final String password) {
        if (!trainerService.isCredentialsValid(username, password)) {
            throw new AuthenticationException("Invalid trainer credentials");
        }
    }
}
