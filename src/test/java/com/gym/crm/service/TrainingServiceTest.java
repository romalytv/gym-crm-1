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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TrainingServiceTest {

    private final TrainingDao trainingDao = org.mockito.Mockito.mock(TrainingDao.class);
    private final TraineeDao traineeDao = org.mockito.Mockito.mock(TraineeDao.class);
    private final TrainerDao trainerDao = org.mockito.Mockito.mock(TrainerDao.class);
    private final TrainingTypeDao trainingTypeDao = org.mockito.Mockito.mock(TrainingTypeDao.class);
    private TrainingServiceImpl service;
    private final TrainingType yoga = new TrainingType("Yoga");

    @BeforeEach
    void setUp() {
        service = new TrainingServiceImpl(trainingDao, traineeDao, trainerDao, trainingTypeDao, new InputValidator());
        when(trainingTypeDao.findByName("Yoga")).thenReturn(Optional.of(yoga));
    }

    @Test
    void createSavesTrainingWhenTraineeAndTrainerExist() {
        final var trainee = new Trainee();
        trainee.setId(1L);
        final var trainer = new Trainer();
        trainer.setId(2L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));
        when(trainerDao.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingDao.save(any(Training.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create(1L, 2L, "Morning", yoga, LocalDate.of(2025, 1, 1), 60);
        assertSame(trainee, t.getTrainee());
        assertSame(trainer, t.getTrainer());
        assertEquals("Morning", t.getTrainingName());
        assertEquals(yoga, t.getTrainingType());
        assertEquals(60, t.getTrainingDuration());
    }

    @Test
    void createFailsForUnknownTraineeOrTrainer() {
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.create(1L, 2L, "X", yoga, LocalDate.now(), 10));
        final var trainee = new Trainee();
        trainee.setId(3L);
        when(traineeDao.findById(3L)).thenReturn(Optional.of(trainee));
        when(trainerDao.findById(4L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.create(3L, 4L, "X", yoga, LocalDate.now(), 10));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void createByUsernamesUsesTrainerSpecialization() {
        final var trainee = new Trainee();
        trainee.setId(1L);
        final var trainer = new Trainer();
        trainer.setId(2L);
        trainer.setSpecialization(yoga);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));
        when(trainerDao.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingDao.save(any(Training.class))).thenAnswer(i -> i.getArgument(0));

        final var training = service.create(
                "john.smith", "anna.brown", "Morning", LocalDate.of(2025, 1, 1), 60);

        assertSame(trainee, training.getTrainee());
        assertSame(trainer, training.getTrainer());
        assertEquals(yoga, training.getTrainingType());
        assertEquals(60, training.getTrainingDuration());
    }

    @Test
    void createValidatesNameAndDuration() {
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, " ", yoga, LocalDate.now(), 10));
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, "X", yoga, LocalDate.now(), 0));
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, "X", null, LocalDate.now(), 10));
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, "X", new TrainingType(" "), LocalDate.now(), 10));
        assertThrows(InvalidInputException.class, () -> service.create(1L, 2L, "X", yoga, null, 10));
    }

    @Test
    void createRejectsUnknownTrainingType() {
        when(trainingTypeDao.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.create(
                        1L, 2L, "Morning", new TrainingType("Unknown"), LocalDate.now(), 10));
        verify(trainingDao, never()).save(any());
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
    void findTraineeTrainingsDelegatesToDaoWithValidatedUsername() {
        final var training = new Training();
        when(trainingDao.findTraineeTrainings("john.smith", null, null, null, null))
                .thenReturn(java.util.List.of(training));
        assertEquals(1, service.findTraineeTrainings("john.smith", null, null, null, null).size());
        assertThrows(InvalidInputException.class,
                () -> service.findTraineeTrainings(" ", null, null, null, null));
    }

    @Test
    void findTrainerTrainingsDelegatesToDaoWithValidatedUsername() {
        final var training = new Training();
        when(trainingDao.findTrainerTrainings("anna.brown", null, null, null))
                .thenReturn(java.util.List.of(training));
        assertEquals(1, service.findTrainerTrainings("anna.brown", null, null, null).size());
        assertThrows(InvalidInputException.class,
                () -> service.findTrainerTrainings(" ", null, null, null));
    }

    @Test
    void trainingHistoryRejectsReversedDateRanges() {
        assertThrows(InvalidInputException.class,
                () -> service.findTraineeTrainings(
                        "john.smith", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 1, 1), null, null));
        assertThrows(InvalidInputException.class,
                () -> service.findTrainerTrainings(
                        "anna.brown", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 1, 1), null));
        verify(trainingDao, never()).findTraineeTrainings(anyString(), any(), any(), any(), any());
        verify(trainingDao, never()).findTrainerTrainings(anyString(), any(), any(), any());
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(trainingDao).findAll();
    }

    @Test
    void findAllTrainingTypesDelegatesToDao() {
        service.findAllTrainingTypes();
        verify(trainingTypeDao).findAll();
    }
}
