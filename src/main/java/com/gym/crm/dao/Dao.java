package com.gym.crm.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {

    T save(T entity);

    T update(T entity);

    Optional<T> findById(Long id);

    List<T> findAll();

    void delete(T entity);
}
