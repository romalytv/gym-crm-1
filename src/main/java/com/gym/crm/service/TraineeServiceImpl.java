package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.model.Trainee;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class TraineeServiceImpl implements TraineeService {

    private final TraineeDao traineeDao;
    private final CredentialsGenerator credentialsGenerator;
    private final InputValidator validator;

    @Override
    public Trainee create(final String firstName, final String lastName, final LocalDate dateOfBirth, final String address) {
        final var first = validator.requireText(firstName, "firstName");
        final var last = validator.requireText(lastName, "lastName");
        log.info("Creating trainee {} {}", first, last);
        final var trainee = new Trainee();
        trainee.setFirstName(first);
        trainee.setLastName(last);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        trainee.setActive(true);
        trainee.setUsername(credentialsGenerator.generateUsername(first, last));
        trainee.setPassword(credentialsGenerator.generatePassword());
        final var saved = traineeDao.save(trainee);
        log.info("Trainee created: {}", saved);
        return saved;
    }

    @Override
    public Trainee update(final Trainee trainee) {
        final var id = validator.requireId(trainee, Trainee::getUserId, "Trainee");
        log.info("Updating trainee id={}", id);
        final var existing = traineeDao.findById(id).orElseThrow(() -> notFound(id));
        existing.setFirstName(validator.requireText(trainee.getFirstName(), "firstName"));
        existing.setLastName(validator.requireText(trainee.getLastName(), "lastName"));
        existing.setDateOfBirth(trainee.getDateOfBirth());
        existing.setAddress(trainee.getAddress());
        existing.setActive(trainee.isActive());
        final var updated = traineeDao.save(existing);
        log.info("Trainee updated: {}", updated);
        return updated;
    }

    @Override
    public void delete(final Long id) {
        log.info("Deleting trainee id={}", id);
        final var existing = findById(id);
        if (!traineeDao.deleteById(existing.getUserId())) {
            throw notFound(id);
        }
    }

    @Override
    public Trainee findById(final Long id) {
        log.debug("Selecting trainee id={}", id);
        return traineeDao.findById(id).orElseThrow(() -> notFound(id));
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
}
