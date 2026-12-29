package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import java.util.List;
import java.util.Optional;

public interface TraineeDao extends Dao<Trainee> {

    Optional<Trainee> findByUsername(String username);

    boolean existsByName(String firstName, String lastName);

    List<Trainer> findNotAssignedTrainers(String traineeUsername);
}
