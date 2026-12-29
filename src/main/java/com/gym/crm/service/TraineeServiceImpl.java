package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.exception.InvalidInputException;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class TraineeServiceImpl implements TraineeService {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final CredentialsGenerator credentialsGenerator;
    private final InputValidator validator;
    private final PasswordHasher passwordHasher;

    @Override
    @Transactional
    public Trainee create(final String firstName, final String lastName, final LocalDate dateOfBirth, final String address) {
        final var first = validator.requireText(firstName, "firstName");
        final var last = validator.requireText(lastName, "lastName");
        if (trainerDao.existsByName(first, last)) {
            throw new InvalidInputException("A trainer with the same first and last name already exists");
        }
        log.info("Creating trainee {} {}", first, last);
        final var trainee = new Trainee();
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        final var user = new User();
        user.setFirstName(first);
        user.setLastName(last);
        user.setActive(true);
        user.setUsername(credentialsGenerator.generateUsername(first, last));
        final var initialPassword = credentialsGenerator.generatePassword();
        user.setPassword(passwordHasher.hash(initialPassword));
        user.setInitialPassword(initialPassword);
        trainee.setUser(user);
        final var saved = traineeDao.save(trainee);
        log.info("Trainee created: {}", saved);
        return saved;
    }

    @Override
    @Transactional
    public Trainee update(final Trainee trainee) {
        final var id = validator.requireId(trainee, Trainee::getId, "Trainee");
        log.info("Updating trainee id={}", id);
        final var existing = traineeDao.findById(id).orElseThrow(() -> notFound(id));
        existing.setDateOfBirth(trainee.getDateOfBirth());
        existing.setAddress(trainee.getAddress());
        final var incomingUser = trainee.getUser();
        if (incomingUser != null) {
            final var existingUser = existing.getUser();
            existingUser.setFirstName(validator.requireText(incomingUser.getFirstName(), "firstName"));
            existingUser.setLastName(validator.requireText(incomingUser.getLastName(), "lastName"));
            existingUser.setActive(incomingUser.isActive());
        }
        final var updated = traineeDao.update(existing);
        log.info("Trainee updated: {}", updated);
        return updated;
    }

    @Override
    @Transactional
    public void delete(final Long id) {
        log.info("Deleting trainee id={}", id);
        final var existing = traineeDao.findById(id).orElseThrow(() -> notFound(id));
        traineeDao.delete(existing);
    }

    @Override
    public Trainee findById(final Long id) {
        log.debug("Selecting trainee id={}", id);
        return traineeDao.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public Trainee findByUsername(final String username) {
        final var value = validator.requireText(username, "username");
        log.debug("Selecting trainee username={}", value);
        return traineeDao.findByUsername(value)
                .orElseThrow(() -> notFound(value));
    }

    @Override
    public boolean isCredentialsValid(final String username, final String password) {
        final var user = validator.requireText(username, "username");
        final var pass = validator.requireText(password, "password");
        return traineeDao.findByUsername(user)
                .map(trainee -> passwordHasher.matches(pass, trainee.getUser().getPassword()))
                .orElse(false);
    }

    @Override
    @Transactional
    public Trainee updateProfileByUsername(
            final String username,
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final String address) {
        return updateProfileByUsername(username, firstName, lastName, dateOfBirth, address, null);
    }

    @Override
    @Transactional
    public Trainee updateProfileByUsername(
            final String username,
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final String address,
            final boolean isActive) {
        return updateProfileByUsername(username, firstName, lastName, dateOfBirth, address, Boolean.valueOf(isActive));
    }

    private Trainee updateProfileByUsername(
            final String username,
            final String firstName,
            final String lastName,
            final LocalDate dateOfBirth,
            final String address,
            final Boolean isActive) {
        final var value = validator.requireText(username, "username");
        final var trainee = traineeDao.findByUsername(value).orElseThrow(() -> notFound(value));
        trainee.getUser().setFirstName(validator.requireText(firstName, "firstName"));
        trainee.getUser().setLastName(validator.requireText(lastName, "lastName"));
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        if (isActive != null) {
            trainee.getUser().setActive(isActive);
        }
        return traineeDao.update(trainee);
    }

    @Override
    @Transactional
    public void changePassword(final String username, final String newPassword) {
        final var value = validator.requireText(username, "username");
        final var password = validator.requireText(newPassword, "newPassword");
        final var trainee = traineeDao.findByUsername(value).orElseThrow(() -> notFound(value));
        trainee.getUser().setPassword(passwordHasher.hash(password));
        traineeDao.update(trainee);
    }

    @Override
    @Transactional
    public void activate(final String username) {
        final var value = validator.requireText(username, "username");
        final var trainee = traineeDao.findByUsername(value).orElseThrow(() -> notFound(value));
        if (trainee.getUser().isActive()) {
            throw new InvalidInputException("Trainee is already active");
        }
        trainee.getUser().setActive(true);
        traineeDao.update(trainee);
    }

    @Override
    @Transactional
    public void deactivate(final String username) {
        final var value = validator.requireText(username, "username");
        final var trainee = traineeDao.findByUsername(value).orElseThrow(() -> notFound(value));
        if (!trainee.getUser().isActive()) {
            throw new InvalidInputException("Trainee is already inactive");
        }
        trainee.getUser().setActive(false);
        traineeDao.update(trainee);
    }

    @Override
    @Transactional
    public void deleteByUsername(final String username) {
        final var value = validator.requireText(username, "username");
        final var trainee = traineeDao.findByUsername(value).orElseThrow(() -> notFound(value));
        traineeDao.delete(trainee);
    }

    @Override
    public List<Trainer> findNotAssignedTrainers(final String traineeUsername) {
        final var value = validator.requireText(traineeUsername, "traineeUsername");
        return traineeDao.findNotAssignedTrainers(value);
    }

    @Override
    @Transactional
    public Trainee updateTrainers(final String traineeUsername, final List<String> trainerUsernames) {
        final var username = validator.requireText(traineeUsername, "traineeUsername");
        if (trainerUsernames == null) {
            throw new InvalidInputException("trainerUsernames must not be null");
        }
        final var uniqueUsernames = toDistinctUsernames(trainerUsernames);
        final var trainee = traineeDao.findByUsername(username).orElseThrow(() -> notFound(username));
        final var trainers = trainerDao.findByUsernames(uniqueUsernames);
        if (trainers.size() != uniqueUsernames.size()) {
            throw new EntityNotFoundException("Trainer", "username", "some provided usernames");
        }
        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(trainers);
        return traineeDao.update(trainee);
    }

    @Override
    public List<Trainee> findAll() {
        log.debug("Selecting all trainees");
        return traineeDao.findAll();
    }

    private EntityNotFoundException notFound(final Long id) {
        log.warn("Trainee id={} not found", id);
        return new EntityNotFoundException("Trainee", id);
    }

    private EntityNotFoundException notFound(final String username) {
        log.warn("Trainee username='{}' not found", username);
        return new EntityNotFoundException("Trainee", "username", username);
    }

    private Set<String> toDistinctUsernames(final List<String> trainerUsernames) {
        final var normalized = new ArrayList<String>(trainerUsernames.size());
        for (String value : trainerUsernames) {
            normalized.add(validator.requireText(value, "trainerUsername"));
        }
        return new LinkedHashSet<>(normalized);
    }
}
