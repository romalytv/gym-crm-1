package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CredentialsGeneratorTest {

    private final TraineeDao traineeDao = mock(TraineeDao.class);
    private final TrainerDao trainerDao = mock(TrainerDao.class);
    private CredentialsGeneratorImpl generator;

    @BeforeEach
    void setUp() {
        generator = new CredentialsGeneratorImpl(traineeDao, trainerDao);
    }

    private static Trainee trainee(String username) {
        final var t = new Trainee();
        final var u = new User();
        u.setUsername(username);
        t.setUser(u);
        return t;
    }

    private static Trainer trainer(String username) {
        final var t = new Trainer();
        final var u = new User();
        u.setUsername(username);
        t.setUser(u);
        return t;
    }

    @Test
    void usernameIsFirstDotLastWhenFree() {
        when(traineeDao.findAll()).thenReturn(List.of());
        when(trainerDao.findAll()).thenReturn(List.of());
        assertEquals("John.Smith", generator.generateUsername("John", "Smith"));
    }

    @Test
    void serialNumberIsAddedWhenUsernameTakenByTraineeOrTrainer() {
        when(traineeDao.findAll()).thenReturn(List.of(trainee("John.Smith"), trainee("John.Smith1")));
        when(trainerDao.findAll()).thenReturn(List.of(trainer("John.Smith2")));
        assertEquals("John.Smith3", generator.generateUsername("John", "Smith"));
    }

    @Test
    void passwordHasTenAlphanumericCharsAndDiffers() {
        final var p1 = generator.generatePassword();
        final var p2 = generator.generatePassword();
        assertEquals(10, p1.length());
        assertTrue(p1.matches("[A-Za-z0-9]{10}"));
        assertNotEquals(p1, p2);
    }
}
