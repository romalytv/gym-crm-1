package com.gym.crm.service;

import com.gym.crm.model.Training;
import com.gym.crm.model.TrainingType;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {

    Training create(Long traineeId, Long trainerId, String trainingName, TrainingType trainingType, LocalDate trainingDate, int trainingDuration);

    Training findById(Long id);

    List<Training> findAll();
}
