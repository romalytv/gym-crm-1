package com.gym.crm.dao;

import com.gym.crm.model.Training;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TrainingDaoImpl extends AbstractHibernateDao<Training> implements TrainingDao {

    public TrainingDaoImpl(SessionFactory sessionFactory) {
        super(Training.class, sessionFactory);
    }

    @Override
    public List<Training> findTraineeTrainings(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerName,
            String trainingTypeName) {
        CriteriaBuilder cb = currentSession().getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);
        root.fetch("trainer", JoinType.INNER).fetch("user", JoinType.INNER);
        root.fetch("trainingType", JoinType.INNER);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("trainee").get("user").get("username"), traineeUsername));

        if (fromDate != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("trainingDate"), fromDate));
        }
        if (toDate != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("trainingDate"), toDate));
        }
        if (trainerName != null && !trainerName.isBlank()) {
            String pattern = "%" + trainerName.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("trainer").get("user").get("firstName")), pattern),
                    cb.like(cb.lower(root.get("trainer").get("user").get("lastName")), pattern),
                    cb.like(cb.lower(root.get("trainer").get("user").get("username")), pattern)
            ));
        }
        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            predicates.add(cb.equal(root.get("trainingType").get("trainingTypeName"), trainingTypeName));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        return currentSession().createQuery(cq).getResultList();
    }

    @Override
    public List<Training> findTrainerTrainings(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeName) {
        CriteriaBuilder cb = currentSession().getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);
        root.fetch("trainee", JoinType.INNER).fetch("user", JoinType.INNER);
        root.fetch("trainingType", JoinType.INNER);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("trainer").get("user").get("username"), trainerUsername));

        if (fromDate != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("trainingDate"), fromDate));
        }
        if (toDate != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("trainingDate"), toDate));
        }
        if (traineeName != null && !traineeName.isBlank()) {
            String pattern = "%" + traineeName.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("trainee").get("user").get("firstName")), pattern),
                    cb.like(cb.lower(root.get("trainee").get("user").get("lastName")), pattern),
                    cb.like(cb.lower(root.get("trainee").get("user").get("username")), pattern)
            ));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        return currentSession().createQuery(cq).getResultList();
    }
}
