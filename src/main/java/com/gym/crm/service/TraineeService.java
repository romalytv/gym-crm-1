package com.gym.crm.service;

import com.gym.crm.model.Trainee;

import java.time.LocalDate;
import java.util.List;

public interface TraineeService {

    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee update(Trainee trainee);

    void delete(Long id);

    Trainee findById(Long id);

    List<Trainee> findAll();
}
