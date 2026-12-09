package com.gym.crm.config;

import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.facade.GymCrmFacade;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(AppConfig.class)
class ApplicationContextTest {

    @Autowired private GymCrmFacade facade;
    @Autowired @Qualifier("traineeStorage") private Map<Long, Trainee> traineeStorage;
    @Autowired @Qualifier("trainerStorage") private Map<Long, Trainer> trainerStorage;

    @Test
    void storagesArePreloadedFromFile() {
        assertTrue(traineeStorage.keySet().containsAll(java.util.List.of(1L, 2L)));
        assertTrue(trainerStorage.keySet().containsAll(java.util.List.of(3L, 4L)));
        assertEquals("Morning Yoga", facade.getTraining(1L).getTrainingName());
        assertEquals("Yoga", trainerStorage.get(3L).getSpecialization().getName());
        assertEquals(LocalDate.of(1995, 4, 12), traineeStorage.get(1L).getDateOfBirth());
    }

    @Test
    void newUsersGetUniqueUsernamesAndPasswords() {
        final var trainee = facade.createTrainee("John", "Smith", LocalDate.of(2000, 1, 1), "Kyiv");
        assertEquals("John.Smith2", trainee.getUsername());
        assertEquals(10, trainee.getPassword().length());

        final var trainer = facade.createTrainer("Anna", "Brown", new TrainingType("Fitness"));
        assertTrue(trainer.getUsername().startsWith("Anna.Brown"));
        assertNotEquals("Anna.Brown", trainer.getUsername()); // Anna.Brown is preloaded
        assertEquals(trainee, facade.getTrainee(trainee.getUserId()));

        facade.deleteTrainee(trainee.getUserId());
        assertThrows(EntityNotFoundException.class, () -> facade.getTrainee(trainee.getUserId()));
    }
}
