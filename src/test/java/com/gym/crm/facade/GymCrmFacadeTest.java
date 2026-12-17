package com.gym.crm.facade;

import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.service.TraineeService;
import com.gym.crm.service.TrainerService;
import com.gym.crm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GymCrmFacadeTest {

    private final TraineeService traineeService = mock(TraineeService.class);
    private final TrainerService trainerService = mock(TrainerService.class);
    private final TrainingService trainingService = mock(TrainingService.class);
    private GymCrmFacade facade;

    private final Trainee trainee = new Trainee();
    private final Trainer trainer = new Trainer();
    private final Training training = new Training();
    private final TrainingType yoga = new TrainingType("Yoga");
    private final LocalDate date = LocalDate.of(2025, 1, 1);

    @BeforeEach
    void setUp() {
        facade = new GymCrmFacade(traineeService, trainerService, trainingService);
    }

    @Test
    void createTraineeDelegatesToTraineeService() {
        when(traineeService.create("John", "Smith", date, "Kyiv")).thenReturn(trainee);
        assertSame(trainee, facade.createTrainee("John", "Smith", date, "Kyiv"));
    }

    @Test
    void updateTraineeDelegatesToTraineeService() {
        when(traineeService.update(trainee)).thenReturn(trainee);
        assertSame(trainee, facade.updateTrainee(trainee));
    }

    @Test
    void deleteTraineeDelegatesToTraineeService() {
        facade.deleteTrainee(1L);
        verify(traineeService).delete(1L);
    }

    @Test
    void getTraineeReturnsTraineeAndPropagatesNotFound() {
        when(traineeService.findById(1L)).thenReturn(trainee);
        when(traineeService.findById(2L)).thenThrow(new EntityNotFoundException("Trainee", 2L));
        assertSame(trainee, facade.getTrainee(1L));
        assertThrows(EntityNotFoundException.class, () -> facade.getTrainee(2L));
    }

    @Test
    void getAllTraineesDelegatesToTraineeService() {
        when(traineeService.findAll()).thenReturn(List.of(trainee));
        assertEquals(List.of(trainee), facade.getAllTrainees());
    }

    @Test
    void createTrainerDelegatesToTrainerService() {
        when(trainerService.create("Anna", "Brown", yoga)).thenReturn(trainer);
        assertSame(trainer, facade.createTrainer("Anna", "Brown", yoga));
    }

    @Test
    void updateTrainerDelegatesToTrainerService() {
        when(trainerService.update(trainer)).thenReturn(trainer);
        assertSame(trainer, facade.updateTrainer(trainer));
    }

    @Test
    void getTrainerReturnsTrainerAndPropagatesNotFound() {
        when(trainerService.findById(1L)).thenReturn(trainer);
        when(trainerService.findById(2L)).thenThrow(new EntityNotFoundException("Trainer", 2L));
        assertSame(trainer, facade.getTrainer(1L));
        assertThrows(EntityNotFoundException.class, () -> facade.getTrainer(2L));
    }

    @Test
    void getAllTrainersDelegatesToTrainerService() {
        when(trainerService.findAll()).thenReturn(List.of(trainer));
        assertEquals(List.of(trainer), facade.getAllTrainers());
    }

    @Test
    void createTrainingDelegatesToTrainingService() {
        when(trainingService.create(1L, 2L, "Morning", yoga, date, 60)).thenReturn(training);
        assertSame(training, facade.createTraining(1L, 2L, "Morning", yoga, date, 60));
    }

    @Test
    void getTrainingReturnsTrainingAndPropagatesNotFound() {
        when(trainingService.findById(1L)).thenReturn(training);
        when(trainingService.findById(2L)).thenThrow(new EntityNotFoundException("Training", 2L));
        assertSame(training, facade.getTraining(1L));
        assertThrows(EntityNotFoundException.class, () -> facade.getTraining(2L));
    }

    @Test
    void getAllTrainingsDelegatesToTrainingService() {
        when(trainingService.findAll()).thenReturn(List.of(training));
        assertEquals(List.of(training), facade.getAllTrainings());
    }
}
