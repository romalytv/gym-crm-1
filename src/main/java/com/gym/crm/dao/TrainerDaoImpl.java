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
                        """
                        select distinct tr from Trainer tr
                        join fetch tr.user u
                        left join fetch tr.specialization
                        left join fetch tr.trainees trainee
                        left join fetch trainee.user
                        where u.username = :username
                        """,
                        Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        return currentSession()
                .createQuery(
                        """
                        select tr.id from Trainer tr
                        join tr.user u
                        where lower(u.firstName) = lower(:firstName)
                          and lower(u.lastName) = lower(:lastName)
                        """,
                        Long.class)
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .setMaxResults(1)
                .uniqueResultOptional()
                .isPresent();
    }

    @Override
    public List<Trainer> findByUsernames(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptyList();
        }
        return currentSession()
                .createQuery(
                        """
                        select tr from Trainer tr
                        join fetch tr.user u
                        join fetch tr.specialization
                        where u.username in :usernames
                        """,
                        Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }
}
