package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.dao.TrainingDao;
import com.gym.crm.dao.TrainingTypeDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class TrainingServiceImpl implements TrainingService {

    private final TrainingDao trainingDao;
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainingTypeDao trainingTypeDao;
    private final InputValidator validator;

    @Override
    @Transactional
    public Training create(final Long traineeId, final Long trainerId, final String trainingName, final TrainingType trainingType, final LocalDate trainingDate, final int trainingDuration) {
        final var name = validator.requireText(trainingName, "trainingName");
        final var duration = (int) validator.requirePositive(trainingDuration, "trainingDuration");
        final var type = requireTrainingType(trainingType);
        final var date = requireDate(trainingDate);
        log.info("Creating training '{}' for trainee={}, trainer={}", name, traineeId, trainerId);
        final var traineeRef = Optional.ofNullable(traineeId)
                .flatMap(traineeDao::findById)
                .orElseThrow(() -> {
                    log.warn("Trainee id={} not found", traineeId);
                    return new EntityNotFoundException("Trainee", traineeId);
                });
        final var trainerRef = Optional.ofNullable(trainerId)
                .flatMap(trainerDao::findById)
                .orElseThrow(() -> {
                    log.warn("Trainer id={} not found", trainerId);
                    return new EntityNotFoundException("Trainer", trainerId);
                });
        final var training = new Training();
        training.setTrainee(traineeRef);
        training.setTrainer(trainerRef);
        training.setTrainingName(name);
        training.setTrainingType(type);
        training.setTrainingDate(date);
        training.setTrainingDuration(duration);
        final var saved = trainingDao.save(training);
        log.info("Training created: {}", saved);
        return saved;
    }

    @Override
    public Training findById(final Long id) {
        log.debug("Selecting training id={}", id);
        return trainingDao.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public List<Training> findTraineeTrainings(
            final String traineeUsername,
            final LocalDate fromDate,
            final LocalDate toDate,
            final String trainerName,
            final String trainingTypeName) {
        final var username = validator.requireText(traineeUsername, "traineeUsername");
        return trainingDao.findTraineeTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
    }

    @Override
    public List<Training> findTrainerTrainings(
            final String trainerUsername,
            final LocalDate fromDate,
            final LocalDate toDate,
            final String traineeName) {
        final var username = validator.requireText(trainerUsername, "trainerUsername");
        return trainingDao.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    @Override
    public List<Training> findAll() {
        log.debug("Selecting all trainings");
        return trainingDao.findAll();
    }

    private EntityNotFoundException notFound(final Long id) {
        log.warn("Training id={} not found", id);
        return new EntityNotFoundException("Training", id);
    }

    private TrainingType requireTrainingType(final TrainingType trainingType) {
        if (trainingType == null) {
            throw new InvalidInputException("trainingType must not be null");
        }
        final var name = validator.requireText(trainingType.getTrainingTypeName(), "trainingType");
        return trainingTypeDao.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("TrainingType", "name", name));
    }

    private LocalDate requireDate(final LocalDate date) {
        if (date == null) {
            throw new InvalidInputException("trainingDate must not be null");
        }
        return date;
    }
}
