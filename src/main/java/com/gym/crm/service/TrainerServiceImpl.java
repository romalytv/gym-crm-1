package com.gym.crm.service;

import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.EntityNotFoundException;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class TrainerServiceImpl implements TrainerService {

    private final TrainerDao trainerDao;
    private final CredentialsGenerator credentialsGenerator;
    private final InputValidator validator;

    @Override
    public Trainer create(String firstName, String lastName, TrainingType specialization) {
        final var first = validator.requireText(firstName, "firstName");
        final var last = validator.requireText(lastName, "lastName");
        log.info("Creating trainer {} {}", first, last);
        final var trainer = new Trainer();
        trainer.setFirstName(first);
        trainer.setLastName(last);
        trainer.setSpecialization(specialization);
        trainer.setActive(true);
        trainer.setUsername(credentialsGenerator.generateUsername(first, last));
        trainer.setPassword(credentialsGenerator.generatePassword());
        final var saved = trainerDao.save(trainer);
        log.info("Trainer created: {}", saved);
        return saved;
    }

    @Override
    public Trainer update(Trainer trainer) {
        final var id = validator.requireId(trainer, Trainer::getUserId, "Trainer");
        log.info("Updating trainer id={}", id);
        return trainerDao.findById(id)
                .map(existing -> trainerDao.save(trainer))
                .orElseThrow(() -> notFound(id));
    }

    @Override
    public Trainer findById(Long id) {
        log.debug("Selecting trainer id={}", id);
        return trainerDao.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public List<Trainer> findAll() {
        log.debug("Selecting all trainers");
        return trainerDao.findAll();
    }

    private EntityNotFoundException notFound(Long id) {
        log.warn("Trainer id={} not found", id);
        return new EntityNotFoundException("Trainer", id);
    }
}