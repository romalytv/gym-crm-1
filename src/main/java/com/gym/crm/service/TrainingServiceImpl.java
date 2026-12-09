package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.dao.TrainingDao;
import com.gym.crm.exception.EntityNotFoundException;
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

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainingServiceImpl implements TrainingService {

    private final TrainingDao trainingDao;
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final InputValidator validator;

    @Override
    public Training create(final Long traineeId, final Long trainerId, final String trainingName, final TrainingType trainingType, final LocalDate trainingDate, final int trainingDuration) {
        final var name = validator.requireText(trainingName, "trainingName");
        final var duration = (int) validator.requirePositive(trainingDuration, "trainingDuration");
        log.info("Creating training '{}' for trainee={}, trainer={}", name, traineeId, trainerId);
        final var traineeRef = Optional.ofNullable(traineeId)
                .flatMap(traineeDao::findById)
                .map(trainee -> trainee.getUserId())
                .orElseThrow(() -> {
                    log.warn("Trainee id={} not found", traineeId);
                    return new EntityNotFoundException("Trainee", traineeId);
                });
        final var trainerRef = Optional.ofNullable(trainerId)
                .flatMap(trainerDao::findById)
                .map(trainer -> trainer.getUserId())
                .orElseThrow(() -> {
                    log.warn("Trainer id={} not found", trainerId);
                    return new EntityNotFoundException("Trainer", trainerId);
                });
        final var training = new Training();
        training.setTraineeId(traineeRef);
        training.setTrainerId(trainerRef);
        training.setTrainingName(name);
        training.setTrainingType(trainingType);
        training.setTrainingDate(trainingDate);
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
    public List<Training> findAll() {
        log.debug("Selecting all trainings");
        return trainingDao.findAll();
    }

    private EntityNotFoundException notFound(final Long id) {
        log.warn("Training id={} not found", id);
        return new EntityNotFoundException("Training", id);
    }
}
