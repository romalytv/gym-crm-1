package com.gym.crm.dao;

import com.gym.crm.model.User;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class UserDaoImpl extends AbstractHibernateDao<User> implements UserDao {

    public UserDaoImpl(SessionFactory sessionFactory) {
        super(User.class, sessionFactory);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return currentSession()
                .createQuery("from User u where u.username = :username", User.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public List<String> findAllUsernamesStartingWith(String prefix) {
        return currentSession()
                .createQuery("select u.username from User u where u.username like :prefix", String.class)
                .setParameter("prefix", prefix + "%")
                .getResultList();
    }
}
