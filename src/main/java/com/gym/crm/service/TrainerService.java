package com.gym.crm.service;

import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;
import java.util.List;

public interface TrainerService {

    Trainer create(String firstName, String lastName, TrainingType specialization);

    Trainer update(Trainer trainer);

    Trainer findById(Long id);

    Trainer findByUsername(String username);

    boolean isCredentialsValid(String username, String password);

    Trainer updateProfileByUsername(String username, String firstName, String lastName, TrainingType specialization);

    Trainer updateProfileByUsername(String username, String firstName, String lastName, boolean isActive);

    void changePassword(String username, String newPassword);

    void activate(String username);

    void deactivate(String username);

    List<Trainer> findAll();
}
