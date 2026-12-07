package com.gym.crm.service;

import com.gym.crm.model.Trainer;
import com.gym.crm.model.TrainingType;

import java.util.List;

public interface TrainerService {

    Trainer create(String firstName, String lastName, TrainingType specialization);

    Trainer update(Trainer trainer);

    Trainer findById(Long id);

    List<Trainer> findAll();
}
