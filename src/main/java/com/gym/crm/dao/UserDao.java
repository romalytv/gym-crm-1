package com.gym.crm.dao;

import com.gym.crm.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDao extends Dao<User> {

    Optional<User> findByUsername(String username);

    List<String> findAllUsernamesStartingWith(String prefix);
}
