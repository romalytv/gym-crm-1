package com.gym.crm.dao;

import com.gym.crm.model.Trainer;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TrainerDaoImpl extends AbstractHibernateDao<Trainer> implements TrainerDao {

    public TrainerDaoImpl(SessionFactory sessionFactory) {
        super(Trainer.class, sessionFactory);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return currentSession()
                .createQuery(
                        "select tr from Trainer tr join fetch tr.user u where u.username = :username",
                        Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public List<Trainer> findByUsernames(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptyList();
        }
        return currentSession()
                .createQuery(
                        "select tr from Trainer tr join fetch tr.user u where u.username in :usernames",
                        Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }
}
