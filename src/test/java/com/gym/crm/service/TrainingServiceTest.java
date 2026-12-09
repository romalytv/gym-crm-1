package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.dao.TrainingDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.service.InputValidator;
import com.gym.crm.service.TrainingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainingServiceTest {

    private final TrainingDao trainingDao = mock(TrainingDao.class);
    private final TraineeDao traineeDao = mock(TraineeDao.class);
    private final TrainerDao trainerDao = mock(TrainerDao.class);
    private TrainingServiceImpl service;
    private final TrainingType yoga = new TrainingType("Yoga");

    @BeforeEach
    void setUp() {
        service = new TrainingServiceImpl(trainingDao, traineeDao, trainerDao, new InputValidator());
    }

    @Test
    void createSavesTrainingWhenTraineeAndTrainerExist() {
        final var trainee = new Trainee();
        trainee.setUserId(1L);
        final var trainer = new Trainer();
        trainer.setUserId(2L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));
        when(trainerDao.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingDao.save(any(Training.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create(1L, 2L, "Morning", yoga, LocalDate.of(2025, 1, 1), 60);
        assertEquals(1L, t.getTraineeId());
        assertEquals(2L, t.getTrainerId());
        assertEquals("Morning", t.getTrainingName());
        assertEquals(yoga, t.getTrainingType());
        assertEquals(60, t.getTrainingDuration());
    }

    @Test
    void createFailsForUnknownTraineeOrTrainer() {
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.create(1L, 2L, "X", yoga, LocalDate.now(), 10));
        final var trainee = new Trainee();
        trainee.setUserId(3L);
        when(traineeDao.findById(3L)).thenReturn(Optional.of(trainee));
        when(trainerDao.findById(4L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.create(3L, 4L, "X", yoga, LocalDate.now(), 10));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createValidatesNameAndDuration() {
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, " ", yoga, LocalDate.now(), 10));
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, "X", yoga, LocalDate.now(), 0));
    }

    @Test
    void findByIdReturnsTrainingOrThrows() {
        final var t = new Training();
        when(trainingDao.findById(1L)).thenReturn(Optional.of(t));
        when(trainingDao.findById(2L)).thenReturn(Optional.empty());
        assertSame(t, service.findById(1L));
        assertThrows(EntityNotFoundException.class, () -> service.findById(2L));
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(trainingDao).findAll();
    }
}
