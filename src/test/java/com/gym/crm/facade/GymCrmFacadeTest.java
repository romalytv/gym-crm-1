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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    void createAndAuthenticateTrainee() {
        when(traineeService.create("John", "Smith", date, "Kyiv")).thenReturn(trainee);
        assertSame(trainee, facade.createTrainee("John", "Smith", date, "Kyiv"));
        when(traineeService.isCredentialsValid("john.smith", "secret")).thenReturn(true);
        assertTrue(facade.authenticateTrainee("john.smith", "secret"));
    }

    @Test
    void traineeOperationsRequireAuthentication() {
        when(traineeService.isCredentialsValid("john.smith", "secret")).thenReturn(true);
        when(traineeService.findByUsername("john.smith")).thenReturn(trainee);
        when(traineeService.updateProfileByUsername("john.smith", "John", "Smith", date, "Kyiv"))
                .thenReturn(trainee);
        when(traineeService.findNotAssignedTrainers("john.smith")).thenReturn(List.of(trainer));
        when(traineeService.updateTrainers("john.smith", List.of("anna.brown"))).thenReturn(trainee);

        assertSame(trainee, facade.getTrainee("john.smith", "secret"));
        assertSame(trainee, facade.updateTraineeProfile("john.smith", "secret", "John", "Smith", date, "Kyiv"));
        facade.changeTraineePassword("john.smith", "secret", "new");
        facade.activateTrainee("john.smith", "secret");
        facade.deactivateTrainee("john.smith", "secret");
        facade.deleteTrainee("john.smith", "secret");
        assertEquals(1, facade.getNotAssignedTrainers("john.smith", "secret").size());
        assertSame(trainee, facade.updateTraineeTrainers("john.smith", "secret", List.of("anna.brown")));

        verify(traineeService).changePassword("john.smith", "new");
        verify(traineeService).activate("john.smith");
        verify(traineeService).deactivate("john.smith");
        verify(traineeService).deleteByUsername("john.smith");

        when(traineeService.isCredentialsValid("john.smith", "bad")).thenReturn(false);
        assertThrows(AuthenticationException.class, () -> facade.getTrainee("john.smith", "bad"));
        assertThrows(AuthenticationException.class,
                () -> facade.updateTraineeProfile("john.smith", "bad", "John", "Smith", date, "Kyiv"));
        assertThrows(AuthenticationException.class, () -> facade.changeTraineePassword("john.smith", "bad", "x"));
        assertThrows(AuthenticationException.class, () -> facade.activateTrainee("john.smith", "bad"));
        assertThrows(AuthenticationException.class, () -> facade.deactivateTrainee("john.smith", "bad"));
        assertThrows(AuthenticationException.class, () -> facade.deleteTrainee("john.smith", "bad"));
        assertThrows(AuthenticationException.class, () -> facade.getNotAssignedTrainers("john.smith", "bad"));
        assertThrows(AuthenticationException.class,
                () -> facade.updateTraineeTrainers("john.smith", "bad", List.of("anna.brown")));
    }

    @Test
    void createAndAuthenticateTrainer() {
        when(trainerService.create("Anna", "Brown", yoga)).thenReturn(trainer);
        assertSame(trainer, facade.createTrainer("Anna", "Brown", yoga));
        when(trainerService.isCredentialsValid("anna.brown", "secret")).thenReturn(true);
        assertTrue(facade.authenticateTrainer("anna.brown", "secret"));
    }

    @Test
    void trainerOperationsRequireAuthentication() {
        when(trainerService.isCredentialsValid("anna.brown", "secret")).thenReturn(true);
        when(trainerService.findByUsername("anna.brown")).thenReturn(trainer);
        when(trainerService.updateProfileByUsername("anna.brown", "Anna", "Brown", yoga)).thenReturn(trainer);

        assertSame(trainer, facade.getTrainer("anna.brown", "secret"));
        assertSame(trainer, facade.updateTrainerProfile("anna.brown", "secret", "Anna", "Brown", yoga));
        facade.changeTrainerPassword("anna.brown", "secret", "new");
        facade.activateTrainer("anna.brown", "secret");
        facade.deactivateTrainer("anna.brown", "secret");
        verify(trainerService).changePassword("anna.brown", "new");
        verify(trainerService).activate("anna.brown");
        verify(trainerService).deactivate("anna.brown");

        when(trainerService.isCredentialsValid("anna.brown", "bad")).thenReturn(false);
        assertThrows(AuthenticationException.class, () -> facade.getTrainer("anna.brown", "bad"));
        assertThrows(AuthenticationException.class,
                () -> facade.updateTrainerProfile("anna.brown", "bad", "Anna", "Brown", yoga));
        assertThrows(AuthenticationException.class, () -> facade.changeTrainerPassword("anna.brown", "bad", "x"));
        assertThrows(AuthenticationException.class, () -> facade.activateTrainer("anna.brown", "bad"));
        assertThrows(AuthenticationException.class, () -> facade.deactivateTrainer("anna.brown", "bad"));
    }

    @Test
    void trainingOperationsRequireAuthentication() {
        when(trainerService.isCredentialsValid("anna.brown", "secret")).thenReturn(true);
        when(traineeService.isCredentialsValid("john.smith", "secret")).thenReturn(true);
        when(trainingService.create(1L, 2L, "Morning", yoga, date, 60)).thenReturn(training);
        when(trainingService.create("john.smith", "anna.brown", "Morning", date, 60)).thenReturn(training);
        when(trainingService.findTraineeTrainings("john.smith", null, null, null, null))
                .thenReturn(List.of(training));
        when(trainingService.findTrainerTrainings("anna.brown", null, null, null))
                .thenReturn(List.of(training));
        when(trainingService.findAllTrainingTypes()).thenReturn(List.of(yoga));

        assertSame(training, facade.createTraining("anna.brown", "secret", 1L, 2L, "Morning", yoga, date, 60));
        assertSame(training, facade.createTraining("anna.brown", "secret", "john.smith", "Morning", date, 60));
        assertEquals(1, facade.getTraineeTrainings("john.smith", "secret", null, null, null, null).size());
        assertEquals(1, facade.getTrainerTrainings("anna.brown", "secret", null, null, null).size());
        assertEquals(1, facade.getTrainingTypes("john.smith", "secret").size());

        when(trainerService.isCredentialsValid("anna.brown", "bad")).thenReturn(false);
        when(traineeService.isCredentialsValid("john.smith", "bad")).thenReturn(false);
        assertThrows(AuthenticationException.class,
                () -> facade.createTraining("anna.brown", "bad", 1L, 2L, "Morning", yoga, date, 60));
        assertThrows(AuthenticationException.class,
                () -> facade.getTraineeTrainings("john.smith", "bad", null, null, null, null));
        assertThrows(AuthenticationException.class,
                () -> facade.getTrainerTrainings("anna.brown", "bad", null, null, null));
        assertThrows(AuthenticationException.class, () -> facade.getTrainingTypes("john.smith", "bad"));
    }
}
