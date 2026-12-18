package com.gym.crm.dao;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

@RequiredArgsConstructor
public abstract class AbstractHibernateDao<T> implements Dao<T> {

    private final Class<T> entityClass;
    protected final SessionFactory sessionFactory;

    protected Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public T save(T entity) {
        currentSession().persist(entity);
        return entity;
    }

    @Override
    public T update(T entity) {
        return currentSession().merge(entity);
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(id)
                .map(entityId -> currentSession().get(entityClass, entityId));
    }

    @Override
    public List<T> findAll() {
        return currentSession()
                .createQuery("from " + entityClass.getSimpleName(), entityClass)
                .getResultList();
    }

    @Override
    public void delete(T entity) {
        currentSession().remove(entity);
    }
}
