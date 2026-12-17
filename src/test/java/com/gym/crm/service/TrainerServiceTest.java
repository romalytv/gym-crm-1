package com.gym.crm.service;

import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import com.gym.crm.service.CredentialsGenerator;
import com.gym.crm.service.InputValidator;
import com.gym.crm.service.TrainerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainerServiceTest {

    private final TrainerDao trainerDao = mock(TrainerDao.class);
    private final CredentialsGenerator credentials = mock(CredentialsGenerator.class);
    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        reset(trainerDao, credentials);
        service = new TrainerServiceImpl(trainerDao, credentials, new InputValidator());
    }

    @Test
    void createSetsCredentialsAndSaves() {
        when(credentials.generateUsername("Anna", "Brown")).thenReturn("Anna.Brown");
        when(credentials.generatePassword()).thenReturn("abcdefghij");
        when(trainerDao.save(any(Trainer.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create("Anna", "Brown", new TrainingType("Yoga"));
        assertEquals("Anna.Brown", t.getUsername());
        assertEquals("abcdefghij", t.getPassword());
        assertEquals(new TrainingType("Yoga"), t.getSpecialization());
        assertTrue(t.isActive());
    }

    @Test
    void createRejectsBlankNames() {
        assertThrows(InvalidInputException.class, () -> service.create("", "Brown", null));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void updateExistingTrainer() {
        final var existing = new Trainer();
        existing.setUserId(1L);
        existing.setUsername("Anna.Brown");
        existing.setPassword("abcdefghij");
        final var updatedInput = new Trainer();
        updatedInput.setUserId(1L);
        updatedInput.setFirstName("Anna");
        updatedInput.setLastName("Brown");
        updatedInput.setSpecialization(new TrainingType("Pilates"));
        updatedInput.setActive(true);
        when(trainerDao.findById(1L)).thenReturn(Optional.of(existing));
        when(trainerDao.save(existing)).thenReturn(existing);
        final var result = service.update(updatedInput);
        assertSame(existing, result);
        assertEquals(new TrainingType("Pilates"), result.getSpecialization());
        assertEquals("Anna.Brown", result.getUsername());
        assertEquals("abcdefghij", result.getPassword());
        verify(trainerDao).save(existing);
    }

    @Test
    void updateThrowsWhenTrainerNotFound() {
        final var t = new Trainer();
        t.setUserId(2L);
        t.setFirstName("Anna");
        t.setLastName("Brown");
        when(trainerDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(t));
        verify(trainerDao, never()).save(any());
    }

    @Test
    void findByIdReturnsTrainerOrThrows() {
        final var t = new Trainer();
        when(trainerDao.findById(1L)).thenReturn(Optional.of(t));
        when(trainerDao.findById(2L)).thenReturn(Optional.empty());
        assertSame(t, service.findById(1L));
        assertThrows(EntityNotFoundException.class, () -> service.findById(2L));
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(trainerDao).findAll();
    }
}
