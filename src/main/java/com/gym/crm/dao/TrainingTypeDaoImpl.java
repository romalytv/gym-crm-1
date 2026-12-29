package com.gym.crm.dao;

import com.gym.crm.model.TrainingType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TrainingTypeDaoImpl implements TrainingTypeDao {

    private final SessionFactory sessionFactory;

    @Override
    public Optional<TrainingType> findById(Long id) {
        return Optional.ofNullable(id)
                .map(typeId -> sessionFactory.getCurrentSession().get(TrainingType.class, typeId));
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        return sessionFactory.getCurrentSession()
                .createQuery("from TrainingType tt where tt.trainingTypeName = :name", TrainingType.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }

    @Override
    public void save(TrainingType trainingType) {
        sessionFactory.getCurrentSession().persist(trainingType);
    }

    @Override
    public List<TrainingType> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from TrainingType", TrainingType.class)
                .getResultList();
    }
}
