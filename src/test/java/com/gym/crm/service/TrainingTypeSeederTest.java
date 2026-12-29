package com.gym.crm.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gym.crm.dao.TrainingTypeDao;
import com.gym.crm.model.TrainingType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;

class TrainingTypeSeederTest {

    private final TrainingTypeDao trainingTypeDao = mock(TrainingTypeDao.class);

    @Test
    void seedsMissingBuiltInTypesWithoutChangingExistingRows() {
        when(trainingTypeDao.findByName("Fitness")).thenReturn(Optional.of(new TrainingType("Fitness")));
        when(trainingTypeDao.findByName("Pilates")).thenReturn(Optional.empty());
        when(trainingTypeDao.findByName("Yoga")).thenReturn(Optional.empty());

        new TrainingTypeSeeder(trainingTypeDao)
                .onApplicationEvent(new ContextRefreshedEvent(mock(ApplicationContext.class)));

        final var savedTypes = ArgumentCaptor.forClass(TrainingType.class);
        verify(trainingTypeDao, times(2)).save(savedTypes.capture());
        assertEquals(
                List.of("Pilates", "Yoga"),
                savedTypes.getAllValues().stream().map(TrainingType::getTrainingTypeName).sorted().toList());
    }
}
