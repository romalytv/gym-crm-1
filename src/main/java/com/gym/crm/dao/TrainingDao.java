package com.gym.crm.dao;

import com.gym.crm.model.Training;
import java.time.LocalDate;
import java.util.List;

public interface TrainingDao extends Dao<Training> {
    List<Training> findTraineeTrainings(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerName,
            String trainingTypeName);

    List<Training> findTrainerTrainings(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeName);
}
