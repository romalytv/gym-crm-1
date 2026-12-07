package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.GymCrmException;
import com.gym.crm.model.User;
import com.gym.crm.service.CredentialsGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@RequiredArgsConstructor
@Component
public class CredentialsGeneratorImpl implements CredentialsGenerator {

    static final int PASSWORD_LENGTH = 10;
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    @Override
    public synchronized String generateUsername(String firstName, String lastName) {
        final var taken = Stream.concat(traineeDao.findAll().stream(), trainerDao.findAll().stream())
                .map(User::getUsername)
                .collect(Collectors.toSet());
        final var base = firstName + "." + lastName;
        final var username = Stream.iterate(0, serial -> serial + 1)
                .map(serial -> serial == 0 ? base : base + serial)
                .filter(candidate -> !taken.contains(candidate))
                .findFirst()
                .orElseThrow(() -> new GymCrmException("Cannot generate username for " + base));
        log.debug("Generated username '{}'", username);
        return username;
    }

    @Override
    public String generatePassword() {
        return random.ints(PASSWORD_LENGTH, 0, ALPHABET.length())
                .mapToObj(ALPHABET::charAt)
                .map(String::valueOf)
                .collect(Collectors.joining());
    }
}