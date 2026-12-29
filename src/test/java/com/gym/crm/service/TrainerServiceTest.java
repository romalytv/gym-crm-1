package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.dao.TrainingTypeDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TrainerServiceTest {

    private final TraineeDao traineeDao = org.mockito.Mockito.mock(TraineeDao.class);
    private final TrainerDao trainerDao = org.mockito.Mockito.mock(TrainerDao.class);
    private final TrainingTypeDao trainingTypeDao = org.mockito.Mockito.mock(TrainingTypeDao.class);
    private final CredentialsGenerator credentials = org.mockito.Mockito.mock(CredentialsGenerator.class);
    private final PasswordHasher passwordHasher = new PasswordHasher();
    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        reset(traineeDao, trainerDao, credentials);
        reset(trainingTypeDao);
        service = new TrainerServiceImpl(
                traineeDao, trainerDao, trainingTypeDao, credentials, new InputValidator(), passwordHasher);
        when(trainingTypeDao.findByName(anyString()))
                .thenAnswer(invocation -> Optional.of(new TrainingType(invocation.getArgument(0, String.class))));
    }

    @Test
    void createSetsCredentialsAndSaves() {
        when(credentials.generateUsername("Anna", "Brown")).thenReturn("Anna.Brown");
        when(credentials.generatePassword()).thenReturn("abcdefghij");
        when(trainerDao.save(any(Trainer.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create("Anna", "Brown", new TrainingType("Yoga"));
        assertEquals("Anna.Brown", t.getUser().getUsername());
        assertEquals("abcdefghij", t.getUser().getInitialPassword());
        assertNotEquals("abcdefghij", t.getUser().getPassword());
        assertTrue(passwordHasher.matches("abcdefghij", t.getUser().getPassword()));
        assertEquals("Yoga", t.getSpecialization().getTrainingTypeName());
        assertTrue(t.getUser().isActive());
    }

    @Test
    void createRejectsBlankNames() {
        assertThrows(InvalidInputException.class, () -> service.create("", "Brown", null));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void createRejectsIdentityAlreadyRegisteredAsTrainee() {
        when(traineeDao.existsByName("Anna", "Brown")).thenReturn(true);

        assertThrows(
                InvalidInputException.class,
                () -> service.create("Anna", "Brown", new TrainingType("Yoga")));

        verify(trainerDao, never()).save(any());
        verifyNoInteractions(credentials);
    }

    @Test
    void updateExistingTrainer() {
        final var existing = new Trainer();
        existing.setId(1L);
        final var existingUser = new User();
        existingUser.setUsername("Anna.Brown");
        existingUser.setPassword("abcdefghij");
        existing.setUser(existingUser);
        final var updatedInput = new Trainer();
        updatedInput.setId(1L);
        updatedInput.setSpecialization(new TrainingType("Pilates"));
        final var updatedUser = new User();
        updatedUser.setFirstName("Anna");
        updatedUser.setLastName("Brown");
        updatedUser.setActive(true);
        updatedInput.setUser(updatedUser);
        when(trainerDao.findById(1L)).thenReturn(Optional.of(existing));
        when(trainerDao.update(existing)).thenReturn(existing);
        final var result = service.update(updatedInput);
        assertSame(existing, result);
        assertEquals("Pilates", result.getSpecialization().getTrainingTypeName());
        assertEquals("Anna.Brown", result.getUser().getUsername());
        assertEquals("abcdefghij", result.getUser().getPassword());
        verify(trainerDao).update(existing);
    }

    @Test
    void updateThrowsWhenTrainerNotFound() {
        final var t = new Trainer();
        t.setId(2L);
        when(trainerDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(t));
        verify(trainerDao, never()).update(any());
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
    void findByUsernameReturnsTrainerOrThrows() {
        final var t = new Trainer();
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(t));
        when(trainerDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertSame(t, service.findByUsername("anna.brown"));
        assertThrows(EntityNotFoundException.class, () -> service.findByUsername("missing"));
    }

    @Test
    void credentialsValidationChecksUsernameAndPassword() {
        final var t = new Trainer();
        final var user = new User();
        user.setPassword(passwordHasher.hash("secret"));
        t.setUser(user);
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(t));
        when(trainerDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertTrue(service.isCredentialsValid("anna.brown", "secret"));
        assertFalse(service.isCredentialsValid("anna.brown", "bad"));
        assertFalse(service.isCredentialsValid("missing", "secret"));
        user.setPassword("secret");
        assertFalse(service.isCredentialsValid("anna.brown", "secret"));
        assertThrows(InvalidInputException.class, () -> service.isCredentialsValid(" ", "secret"));
        assertThrows(InvalidInputException.class, () -> service.isCredentialsValid("anna.brown", " "));
    }

    @Test
    void updateProfileByUsernameUpdatesCoreFields() {
        final var trainer = new Trainer();
        final var user = new User();
        trainer.setUser(user);
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));
        when(trainerDao.update(trainer)).thenReturn(trainer);

        final var updated = service.updateProfileByUsername(
                "anna.brown", "Anna", "Brown", new TrainingType("Yoga"));

        assertSame(trainer, updated);
        assertEquals("Anna", updated.getUser().getFirstName());
        assertEquals("Brown", updated.getUser().getLastName());
        assertEquals("Yoga", updated.getSpecialization().getTrainingTypeName());
        verify(trainerDao).update(trainer);
    }

    @Test
    void updateProfileByUsernameSetsActiveState() {
        final var trainer = new Trainer();
        final var user = new User();
        user.setActive(true);
        trainer.setUser(user);
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));
        when(trainerDao.update(trainer)).thenReturn(trainer);

        service.updateProfileByUsername("anna.brown", "Anna", "Brown", false);

        assertFalse(trainer.getUser().isActive());
        verify(trainerDao).update(trainer);
    }

    @Test
    void createAndUpdateRejectUnknownSpecialization() {
        when(trainingTypeDao.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.create("Anna", "Brown", new TrainingType("Unknown")));

        final var trainer = new Trainer();
        trainer.setUser(new User());
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));
        trainer.getUser().setFirstName("Anna");
        trainer.getUser().setLastName("Brown");

        assertThrows(EntityNotFoundException.class,
                () -> service.updateProfileByUsername(
                        "anna.brown", "Anna", "Brown", new TrainingType("Unknown")));
    }

    @Test
    void changeActivateDeactivateDelegateToDao() {
        final var trainer = new Trainer();
        final var user = new User();
        user.setActive(true);
        user.setPassword("old");
        trainer.setUser(user);
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));

        service.changePassword("anna.brown", "new");
        assertTrue(passwordHasher.matches("new", trainer.getUser().getPassword()));
        assertFalse(passwordHasher.matches("old", trainer.getUser().getPassword()));
        verify(trainerDao).update(trainer);

        service.deactivate("anna.brown");
        assertFalse(trainer.getUser().isActive());
        verify(trainerDao, org.mockito.Mockito.times(2)).update(trainer);

        service.activate("anna.brown");
        assertTrue(trainer.getUser().isActive());
        verify(trainerDao, org.mockito.Mockito.times(3)).update(trainer);
    }

    @Test
    void activateDeactivateAreNonIdempotent() {
        final var trainer = new Trainer();
        final var user = new User();
        user.setActive(true);
        trainer.setUser(user);
        when(trainerDao.findByUsername("anna.brown")).thenReturn(Optional.of(trainer));
        assertThrows(InvalidInputException.class, () -> service.activate("anna.brown"));

        user.setActive(false);
        assertThrows(InvalidInputException.class, () -> service.deactivate("anna.brown"));
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(trainerDao).findAll();
    }
}
