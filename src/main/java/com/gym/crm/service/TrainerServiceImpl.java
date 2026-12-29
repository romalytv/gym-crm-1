package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.dao.TrainingTypeDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import com.gym.crm.model.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class TrainerServiceImpl implements TrainerService {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainingTypeDao trainingTypeDao;
    private final CredentialsGenerator credentialsGenerator;
    private final InputValidator validator;
    private final PasswordHasher passwordHasher;

    @Override
    @Transactional
    public Trainer create(final String firstName, final String lastName, final TrainingType specialization) {
        final var first = validator.requireText(firstName, "firstName");
        final var last = validator.requireText(lastName, "lastName");
        if (traineeDao.existsByName(first, last)) {
            throw new InvalidInputException("A trainee with the same first and last name already exists");
        }
        log.info("Creating trainer {} {}", first, last);
        final var trainer = new Trainer();
        trainer.setSpecialization(requireSpecialization(specialization));
        final var user = new User();
        user.setFirstName(first);
        user.setLastName(last);
        user.setActive(true);
        user.setUsername(credentialsGenerator.generateUsername(first, last));
        final var initialPassword = credentialsGenerator.generatePassword();
        user.setPassword(passwordHasher.hash(initialPassword));
        user.setInitialPassword(initialPassword);
        trainer.setUser(user);
        final var saved = trainerDao.save(trainer);
        log.info("Trainer created: {}", saved);
        return saved;
    }

    @Override
    @Transactional
    public Trainer update(final Trainer trainer) {
        final var id = validator.requireId(trainer, Trainer::getId, "Trainer");
        log.info("Updating trainer id={}", id);
        final var existing = trainerDao.findById(id).orElseThrow(() -> notFound(id));
        existing.setSpecialization(requireSpecialization(trainer.getSpecialization()));
        final var incomingUser = trainer.getUser();
        if (incomingUser != null) {
            final var existingUser = existing.getUser();
            existingUser.setFirstName(validator.requireText(incomingUser.getFirstName(), "firstName"));
            existingUser.setLastName(validator.requireText(incomingUser.getLastName(), "lastName"));
            existingUser.setActive(incomingUser.isActive());
        }
        final var updated = trainerDao.update(existing);
        log.info("Trainer updated: {}", updated);
        return updated;
    }

    @Override
    public Trainer findById(final Long id) {
        log.debug("Selecting trainer id={}", id);
        return trainerDao.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public Trainer findByUsername(final String username) {
        final var value = validator.requireText(username, "username");
        log.debug("Selecting trainer username={}", value);
        return trainerDao.findByUsername(value)
                .orElseThrow(() -> notFound(value));
    }

    @Override
    public boolean isCredentialsValid(final String username, final String password) {
        final var user = validator.requireText(username, "username");
        final var pass = validator.requireText(password, "password");
        return trainerDao.findByUsername(user)
                .map(trainer -> passwordHasher.matches(pass, trainer.getUser().getPassword()))
                .orElse(false);
    }

    @Override
    @Transactional
    public Trainer updateProfileByUsername(
            final String username,
            final String firstName,
            final String lastName,
            final TrainingType specialization) {
        final var value = validator.requireText(username, "username");
        final var trainer = trainerDao.findByUsername(value).orElseThrow(() -> notFound(value));
        trainer.getUser().setFirstName(validator.requireText(firstName, "firstName"));
        trainer.getUser().setLastName(validator.requireText(lastName, "lastName"));
        trainer.setSpecialization(requireSpecialization(specialization));
        return trainerDao.update(trainer);
    }

    @Override
    @Transactional
    public Trainer updateProfileByUsername(
            final String username,
            final String firstName,
            final String lastName,
            final boolean isActive) {
        final var value = validator.requireText(username, "username");
        final var trainer = trainerDao.findByUsername(value).orElseThrow(() -> notFound(value));
        trainer.getUser().setFirstName(validator.requireText(firstName, "firstName"));
        trainer.getUser().setLastName(validator.requireText(lastName, "lastName"));
        trainer.getUser().setActive(isActive);
        return trainerDao.update(trainer);
    }

    @Override
    @Transactional
    public void changePassword(final String username, final String newPassword) {
        final var value = validator.requireText(username, "username");
        final var password = validator.requireText(newPassword, "newPassword");
        final var trainer = trainerDao.findByUsername(value).orElseThrow(() -> notFound(value));
        trainer.getUser().setPassword(passwordHasher.hash(password));
        trainerDao.update(trainer);
    }

    @Override
    @Transactional
    public void activate(final String username) {
        final var value = validator.requireText(username, "username");
        final var trainer = trainerDao.findByUsername(value).orElseThrow(() -> notFound(value));
        if (trainer.getUser().isActive()) {
            throw new InvalidInputException("Trainer is already active");
        }
        trainer.getUser().setActive(true);
        trainerDao.update(trainer);
    }

    @Override
    @Transactional
    public void deactivate(final String username) {
        final var value = validator.requireText(username, "username");
        final var trainer = trainerDao.findByUsername(value).orElseThrow(() -> notFound(value));
        if (!trainer.getUser().isActive()) {
            throw new InvalidInputException("Trainer is already inactive");
        }
        trainer.getUser().setActive(false);
        trainerDao.update(trainer);
    }

    @Override
    public List<Trainer> findAll() {
        log.debug("Selecting all trainers");
        return trainerDao.findAll();
    }

    private EntityNotFoundException notFound(final Long id) {
        log.warn("Trainer id={} not found", id);
        return new EntityNotFoundException("Trainer", id);
    }

    private EntityNotFoundException notFound(final String username) {
        log.warn("Trainer username='{}' not found", username);
        return new EntityNotFoundException("Trainer", "username", username);
    }

    private TrainingType requireSpecialization(final TrainingType specialization) {
        if (specialization == null) {
            throw new InvalidInputException("specialization must not be null");
        }
        final var name = validator.requireText(specialization.getTrainingTypeName(), "specialization");
        return trainingTypeDao.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("TrainingType", "name", name));
    }
}
