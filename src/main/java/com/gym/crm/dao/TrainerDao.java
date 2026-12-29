package com.gym.crm.dao;

import com.gym.crm.model.Trainer;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TrainerDao extends Dao<Trainer> {

    Optional<Trainer> findByUsername(String username);

    boolean existsByName(String firstName, String lastName);

    List<Trainer> findByUsernames(Collection<String> usernames);
}
