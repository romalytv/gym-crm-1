package com.gym.crm.service;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;

import java.time.LocalDate;
import java.util.List;

public interface TraineeService {

    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee update(Trainee trainee);

    void delete(Long id);

    Trainee findById(Long id);

    Trainee findByUsername(String username);

    boolean isCredentialsValid(String username, String password);

    Trainee updateProfileByUsername(String username, String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee updateProfileByUsername(
            String username, String firstName, String lastName, LocalDate dateOfBirth, String address, boolean isActive);

    void changePassword(String username, String newPassword);

    void activate(String username);

    void deactivate(String username);

    void deleteByUsername(String username);

    List<Trainer> findNotAssignedTrainers(String traineeUsername);

    Trainee updateTrainers(String traineeUsername, List<String> trainerUsernames);

    List<Trainee> findAll();
}
