package com.gym.crm.dao;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public abstract class AbstractInMemoryDao<T> implements Dao<T> {

    private final AtomicLong idSequence = new AtomicLong(0);
    protected final Map<Long, T> storage;

    protected AbstractInMemoryDao(final Map<Long, T> storage) {
        this.storage = storage;
    }

    protected abstract Long getId(final T entity);

    protected abstract void setId(final T entity, final Long id);

    @Override
    public synchronized T save(final T entity) {
        final var id = Optional.ofNullable(getId(entity)).orElseGet(this::nextId);
        setId(entity, id);
        storage.put(id, entity);
        return entity;
    }

    @Override
    public Optional<T> findById(final Long id) {
        return Optional.ofNullable(id).map(storage::get);
    }

    @Override
    public List<T> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public synchronized boolean deleteById(final Long id) {
        return Optional.ofNullable(id).map(storage::remove).isPresent();
    }

    private Long nextId() {
        return idSequence.incrementAndGet();
    }
}
