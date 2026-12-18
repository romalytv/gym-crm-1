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
                        "select t from Trainee t join fetch t.user u where u.username = :username",
                        Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public List<Trainer> findNotAssignedTrainers(String traineeUsername) {
        return currentSession()
                .createQuery(
                        """
                        select tr from Trainer tr
                        join fetch tr.user
                        where tr.id not in (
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
