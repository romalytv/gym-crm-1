package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.service.CredentialsGenerator;
import com.gym.crm.service.InputValidator;
import com.gym.crm.service.TraineeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TraineeServiceTest {

    private final TraineeDao traineeDao = mock(TraineeDao.class);
    private final CredentialsGenerator credentials = mock(CredentialsGenerator.class);
    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TraineeServiceImpl(traineeDao, credentials, new InputValidator());
    }

    @Test
    void createSetsCredentialsAndSaves() {
        when(credentials.generateUsername("John", "Smith")).thenReturn("John.Smith");
        when(credentials.generatePassword()).thenReturn("1234567890");
        when(traineeDao.save(any(Trainee.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create("John", "Smith", LocalDate.of(1990, 1, 1), "Kyiv");
        assertEquals("John.Smith", t.getUsername());
        assertEquals("1234567890", t.getPassword());
        assertTrue(t.isActive());
        assertEquals("Kyiv", t.getAddress());
        verify(traineeDao).save(t);
    }

    @Test
    void createRejectsBlankNames() {
        assertThrows(InvalidInputException.class, () -> service.create(" ", "Smith", null, null));
        assertThrows(InvalidInputException.class, () -> service.create("John", null, null, null));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void updateSavesExistingTrainee() {
        final var t = new Trainee();
        t.setUserId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(t));
        when(traineeDao.save(t)).thenReturn(t);
        assertSame(t, service.update(t));
    }

    @Test
    void updateFailsForUnknownOrIdlessTrainee() {
        final var t = new Trainee();
        assertThrows(InvalidInputException.class, () -> service.update(t));
        t.setUserId(9L);
        when(traineeDao.findById(9L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(t));
        verify(traineeDao, never()).save(any());
    }

    @Test
    void deleteRemovesExistingTrainee() {
        final var t = new Trainee();
        t.setUserId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(t));
        when(traineeDao.deleteById(1L)).thenReturn(true);
        service.delete(1L);
        verify(traineeDao).deleteById(1L);
    }

    @Test
    void deleteThrowsForUnknownTrainee() {
        when(traineeDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.delete(2L));
        verify(traineeDao, never()).deleteById(any());
    }

    @Test
    void findByIdReturnsTraineeOrThrows() {
        final var t = new Trainee();
        when(traineeDao.findById(1L)).thenReturn(Optional.of(t));
        when(traineeDao.findById(2L)).thenReturn(Optional.empty());
        assertSame(t, service.findById(1L));
        assertThrows(EntityNotFoundException.class, () -> service.findById(2L));
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(traineeDao).findAll();
    }
}