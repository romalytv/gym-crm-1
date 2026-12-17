package com.gym.crm.config;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationContextTest {

    @Test
    void entitiesUseUserAsCredentialContainer() {
        final var user = new User();
        user.setUsername("John.Smith");
        user.setPassword("1234567890");
        user.setActive(true);

        final var trainee = new Trainee();
        trainee.setUser(user);
        assertSame(user, trainee.getUser());
        assertEquals("John.Smith", trainee.getUser().getUsername());
        assertTrue(trainee.getUser().isActive());
    }

    @Test
    void trainingReferencesTraineeTrainerAndType() {
        final var trainee = new Trainee();
        trainee.setId(1L);
        final var trainer = new Trainer();
        trainer.setId(2L);
        final var type = new TrainingType("Yoga");

        final var training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(type);

        assertSame(trainee, training.getTrainee());
        assertSame(trainer, training.getTrainer());
        assertEquals("Yoga", training.getTrainingType().getTrainingTypeName());
    }
}
