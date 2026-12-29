package com.gym.crm.service;

import com.gym.crm.dao.TrainingTypeDao;
import com.gym.crm.model.TrainingType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TrainingTypeSeeder implements ApplicationListener<ContextRefreshedEvent> {

    private static final List<String> TRAINING_TYPES = List.of("Fitness", "Pilates", "Yoga");
    private final TrainingTypeDao trainingTypeDao;

    @Override
    @Transactional
    public void onApplicationEvent(final ContextRefreshedEvent event) {
        for (final var name : TRAINING_TYPES) {
            if (trainingTypeDao.findByName(name).isEmpty()) {
                trainingTypeDao.save(new TrainingType(name));
            }
        }
    }
}
