package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TraineeDaoImpl extends AbstractHibernateDao<Trainee> implements TraineeDao {

    public TraineeDaoImpl(SessionFactory sessionFactory) {
        super(Trainee.class, sessionFactory);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return currentSession()
                .createQuery(
                        """
                        select distinct t from Trainee t
                        join fetch t.user u
                        left join fetch t.trainers tr
                        left join fetch tr.user
                        left join fetch tr.specialization
                        where u.username = :username
                        """,
                        Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        return currentSession()
                .createQuery(
                        """
                        select t.id from Trainee t
                        join t.user u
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
    public List<Trainer> findNotAssignedTrainers(String traineeUsername) {
        return currentSession()
                .createQuery(
                        """
                        select tr from Trainer tr
                        join fetch tr.user
                        join fetch tr.specialization
                        where tr.user.active = true
                          and tr.id not in (
                            select assigned.id from Trainee t
                            join t.trainers assigned
                            where t.user.username = :username
                          )
                        """,
                        Trainer.class)
                .setParameter("username", traineeUsername)
                .getResultList();
    }
}
