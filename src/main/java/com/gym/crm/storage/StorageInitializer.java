package com.gym.crm.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gym.crm.exception.StorageInitializationException;
import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import com.gym.crm.model.Training;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StorageInitializer implements BeanPostProcessor {

    public static final String TRAINEE_STORAGE = "traineeStorage";
    public static final String TRAINER_STORAGE = "trainerStorage";
    public static final String TRAINING_STORAGE = "trainingStorage";

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Setter
    private ResourceLoader resourceLoader = new DefaultResourceLoader();

    @Setter(onMethod_ = @Value("${storage.init.file}"))
    private String dataFile;

    private JsonNode root;

    @Override
    public Object postProcessAfterInitialization(final Object bean, final String beanName) throws BeansException {
        if (bean instanceof Map<?, ?>) {
            switch (beanName) {
                case TRAINEE_STORAGE -> load(castMap(bean), "trainees",
                        new TypeReference<>() { }, Trainee::getUserId);
                case TRAINER_STORAGE -> load(castMap(bean), "trainers",
                        new TypeReference<>() { }, Trainer::getUserId);
                case TRAINING_STORAGE -> load(castMap(bean), "trainings",
                        new TypeReference<>() { }, Training::getId);
                default -> { }
            }
        }
        return bean;
    }

    @SuppressWarnings("unchecked")
    private <T> Map<Long, T> castMap(final Object bean) {
        return (Map<Long, T>) bean;
    }

    private <T> void load(final Map<Long, T> storage, final String section, final TypeReference<List<T>> type, final Function<T, Long> idOf) {
        final var items = Optional.of(readRoot().path(section))
                .filter(node -> !node.isMissingNode() && !node.isNull())
                .map(node -> parse(node, type, section))
                .orElseGet(() -> {
                    log.warn("Section '{}' not found in {}", section, dataFile);
                    return List.of();
                });
        items.forEach(item -> {
            final var id = Objects.requireNonNull(idOf.apply(item), "Entity id must not be null in section '%s'".formatted(section));
            storage.put(id, item);
        });
        log.info("Storage initialised with {} '{}' record(s) from {}", items.size(), section, dataFile);
    }

    private <T> List<T> parse(final JsonNode node, final TypeReference<List<T>> type, final String section) {
        try {
            return mapper.readValue(mapper.treeAsTokens(node), type);
        } catch (final IOException e) {
            throw new StorageInitializationException(
                    "Cannot initialise storage '%s' from %s".formatted(section, dataFile), e);
        }
    }

    private JsonNode readRoot() {
        if (root == null) {
            try (final var in = resourceLoader.getResource(dataFile).getInputStream()) {
                root = mapper.readTree(in);
            } catch (final IOException e) {
                throw new StorageInitializationException("Cannot read data file %s".formatted(dataFile), e);
            }
        }
        return root;
    }
}
