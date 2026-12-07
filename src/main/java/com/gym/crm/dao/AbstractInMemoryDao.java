package com.gym.crm.dao;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public abstract class AbstractInMemoryDao<T> implements Dao<T> {

    protected Map<Long, T> storage;

    protected abstract Long getId(T entity);

    protected abstract void setId(T entity, Long id);

    @Override
    public synchronized T save(T entity) {
        final var id = Optional.ofNullable(getId(entity)).orElseGet(this::nextId);
        setId(entity, id);
        storage.put(id, entity);
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(id).map(storage::get);
    }

    @Override
    public List<T> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return Optional.ofNullable(id).map(storage::remove).isPresent();
    }

    private Long nextId() {
        return storage.keySet().stream().max(Long::compare).map(max -> max + 1).orElse(1L);
    }
}
