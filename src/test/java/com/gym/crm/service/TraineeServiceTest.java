package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.User;
import java.time.LocalDate;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TraineeServiceTest {

    private final TraineeDao traineeDao = org.mockito.Mockito.mock(TraineeDao.class);
    private final TrainerDao trainerDao = org.mockito.Mockito.mock(TrainerDao.class);
    private final CredentialsGenerator credentials = org.mockito.Mockito.mock(CredentialsGenerator.class);
    private final PasswordHasher passwordHasher = new PasswordHasher();
    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        reset(traineeDao, trainerDao, credentials);
        service = new TraineeServiceImpl(traineeDao, trainerDao, credentials, new InputValidator(), passwordHasher);
    }

    @Test
    void createSetsCredentialsAndSaves() {
        when(credentials.generateUsername("John", "Smith")).thenReturn("John.Smith");
        when(credentials.generatePassword()).thenReturn("1234567890");
        when(traineeDao.save(any(Trainee.class))).thenAnswer(i -> i.getArgument(0));
        final var t = service.create("John", "Smith", LocalDate.of(1990, 1, 1), "Kyiv");
        assertEquals("John.Smith", t.getUser().getUsername());
        assertEquals("1234567890", t.getUser().getInitialPassword());
        assertNotEquals("1234567890", t.getUser().getPassword());
        assertTrue(passwordHasher.matches("1234567890", t.getUser().getPassword()));
        assertTrue(t.getUser().isActive());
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
    void createRejectsIdentityAlreadyRegisteredAsTrainer() {
        when(trainerDao.existsByName("John", "Smith")).thenReturn(true);

        assertThrows(InvalidInputException.class, () -> service.create("John", "Smith", null, null));

        verify(traineeDao, never()).save(any());
        verifyNoInteractions(credentials);
    }

    @Test
    void updateSavesExistingTrainee() {
        final var existing = new Trainee();
        existing.setId(1L);
        final var existingUser = new User();
        existingUser.setUsername("John.Smith");
        existingUser.setPassword("secret");
        existing.setUser(existingUser);
        final var updatedInput = new Trainee();
        updatedInput.setId(1L);
        updatedInput.setAddress("Lviv");
        final var updatedUser = new User();
        updatedUser.setFirstName("John");
        updatedUser.setLastName("Smith");
        updatedUser.setActive(true);
        updatedInput.setUser(updatedUser);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(existing));
        when(traineeDao.update(existing)).thenReturn(existing);
        final var result = service.update(updatedInput);
        assertSame(existing, result);
        assertEquals("Lviv", result.getAddress());
        assertEquals("John.Smith", result.getUser().getUsername());
        assertEquals("secret", result.getUser().getPassword());
        verify(traineeDao).update(existing);
    }

    @Test
    void updateFailsForUnknownOrIdlessTrainee() {
        final var t = new Trainee();
        assertThrows(InvalidInputException.class, () -> service.update(t));
        t.setId(9L);
        when(traineeDao.findById(9L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(t));
        verify(traineeDao, never()).update(any());
    }

    @Test
    void deleteRemovesExistingTrainee() {
        final var t = new Trainee();
        t.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(t));
        service.delete(1L);
        verify(traineeDao).delete(t);
    }

    @Test
    void deleteThrowsForUnknownTrainee() {
        when(traineeDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.delete(2L));
        verify(traineeDao, never()).delete(any());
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
    void findByUsernameReturnsTraineeOrThrows() {
        final var t = new Trainee();
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(t));
        when(traineeDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertSame(t, service.findByUsername("john.smith"));
        assertThrows(EntityNotFoundException.class, () -> service.findByUsername("missing"));
    }

    @Test
    void credentialsValidationChecksUsernameAndPassword() {
        final var t = new Trainee();
        final var user = new User();
        user.setPassword(passwordHasher.hash("secret"));
        t.setUser(user);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(t));
        when(traineeDao.findByUsername("missing")).thenReturn(Optional.empty());
        assertTrue(service.isCredentialsValid("john.smith", "secret"));
        assertFalse(service.isCredentialsValid("john.smith", "bad"));
        assertFalse(service.isCredentialsValid("missing", "secret"));
        user.setPassword("secret");
        assertFalse(service.isCredentialsValid("john.smith", "secret"));
        assertThrows(InvalidInputException.class, () -> service.isCredentialsValid(" ", "secret"));
        assertThrows(InvalidInputException.class, () -> service.isCredentialsValid("john.smith", " "));
    }

    @Test
    void updateProfileByUsernameUpdatesCoreFields() {
        final var trainee = new Trainee();
        final var user = new User();
        trainee.setUser(user);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        final var updated = service.updateProfileByUsername(
                "john.smith", "John", "Smith", LocalDate.of(1990, 1, 1), "Kyiv");

        assertSame(trainee, updated);
        assertEquals("John", updated.getUser().getFirstName());
        assertEquals("Smith", updated.getUser().getLastName());
        assertEquals("Kyiv", updated.getAddress());
        verify(traineeDao).update(trainee);
    }

    @Test
    void updateProfileByUsernameSetsActiveState() {
        final var trainee = new Trainee();
        final var user = new User();
        user.setActive(true);
        trainee.setUser(user);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        service.updateProfileByUsername("john.smith", "John", "Smith", null, null, false);

        assertFalse(trainee.getUser().isActive());
        verify(traineeDao).update(trainee);
    }

    @Test
    void changeActivateDeactivateAndDeleteByUsernameDelegateToDao() {
        final var trainee = new Trainee();
        final var user = new User();
        user.setActive(true);
        user.setPassword("old");
        trainee.setUser(user);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));

        service.changePassword("john.smith", "new");
        assertTrue(passwordHasher.matches("new", trainee.getUser().getPassword()));
        assertFalse(passwordHasher.matches("old", trainee.getUser().getPassword()));
        verify(traineeDao).update(trainee);

        service.deactivate("john.smith");
        assertFalse(trainee.getUser().isActive());
        verify(traineeDao, org.mockito.Mockito.times(2)).update(trainee);

        service.activate("john.smith");
        assertTrue(trainee.getUser().isActive());
        verify(traineeDao, org.mockito.Mockito.times(3)).update(trainee);

        service.deleteByUsername("john.smith");
        verify(traineeDao).delete(trainee);
    }

    @Test
    void activateDeactivateAreNonIdempotent() {
        final var trainee = new Trainee();
        final var user = new User();
        user.setActive(true);
        trainee.setUser(user);
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        assertThrows(InvalidInputException.class, () -> service.activate("john.smith"));

        user.setActive(false);
        assertThrows(InvalidInputException.class, () -> service.deactivate("john.smith"));
    }

    @Test
    void findNotAssignedAndUpdateTrainersByUsername() {
        when(traineeDao.findNotAssignedTrainers("john.smith")).thenReturn(java.util.List.of(new Trainer()));
        assertEquals(1, service.findNotAssignedTrainers("john.smith").size());

        final var trainee = new Trainee();
        final var first = trainer("anna.brown");
        final var second = trainer("mike.tyson");
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsernames(java.util.Set.of("anna.brown", "mike.tyson")))
                .thenReturn(java.util.List.of(first, second));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        final var updated = service.updateTrainers("john.smith", java.util.List.of("anna.brown", "mike.tyson"));
        assertSame(trainee, updated);
        assertEquals(2, updated.getTrainers().size());
        verify(traineeDao).update(trainee);
    }

    @Test
    void updateTrainersValidatesInputAndExistingTrainers() {
        assertThrows(InvalidInputException.class, () -> service.updateTrainers("john.smith", null));
        assertThrows(InvalidInputException.class, () -> service.updateTrainers(" ", java.util.List.of("anna.brown")));

        final var trainee = new Trainee();
        when(traineeDao.findByUsername("john.smith")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsernames(java.util.Set.of("anna.brown")))
                .thenReturn(java.util.List.of());
        assertThrows(EntityNotFoundException.class, () -> service.updateTrainers("john.smith", java.util.List.of("anna.brown")));
    }

    private Trainer trainer(String username) {
        final var trainer = new Trainer();
        final var user = new User();
        user.setUsername(username);
        trainer.setUser(user);
        return trainer;
    }

    @Test
    void findAllDelegatesToDao() {
        service.findAll();
        verify(traineeDao).findAll();
    }
}
