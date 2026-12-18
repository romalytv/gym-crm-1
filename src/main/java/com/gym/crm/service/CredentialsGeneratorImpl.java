package com.gym.crm.service;

import com.gym.crm.dao.TraineeDao;
import com.gym.crm.dao.TrainerDao;
import com.gym.crm.exception.GymCrmException;
import java.security.SecureRandom;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class CredentialsGeneratorImpl implements CredentialsGenerator {

    static final int PASSWORD_LENGTH = 10;
    private static final int MAX_USERNAME_ATTEMPTS = 10_000;
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom random = new SecureRandom();
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final Map<String, AtomicInteger> suffixCounters = new ConcurrentHashMap<>();

    @Override
    public synchronized String generateUsername(final String firstName, final String lastName) {
        final var base = firstName + "." + lastName;
        final var taken = collectExistingUsernames();
        if (!taken.contains(base)) {
            suffixCounters.computeIfAbsent(base, key -> new AtomicInteger(1));
            log.debug("Generated username '{}'", base);
            return base;
        }
        final var counter = suffixCounters.computeIfAbsent(base, key -> new AtomicInteger(1));
        for (int attempt = 0; attempt < MAX_USERNAME_ATTEMPTS; attempt++) {
            final var suffix = counter.getAndIncrement();
            final var candidate = base + suffix;
            if (!taken.contains(candidate)) {
                log.debug("Generated username '{}'", candidate);
                return candidate;
            }
        }
        throw new GymCrmException("Cannot generate username for %s".formatted(base));
    }

    @Override
    public String generatePassword() {
        return random.ints(PASSWORD_LENGTH, 0, ALPHABET.length())
                .mapToObj(ALPHABET::charAt)
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    private Set<String> collectExistingUsernames() {
        final var traineeUsernames = traineeDao.findAll().stream()
                .map(trainee -> trainee.getUser())
                .filter(user -> user != null && user.getUsername() != null)
                .map(user -> user.getUsername());
        final var trainerUsernames = trainerDao.findAll().stream()
                .map(trainer -> trainer.getUser())
                .filter(user -> user != null && user.getUsername() != null)
                .map(user -> user.getUsername());
        return Stream.concat(traineeUsernames, trainerUsernames)
                .collect(Collectors.toSet());
    }
}
