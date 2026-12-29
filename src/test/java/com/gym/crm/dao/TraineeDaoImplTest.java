package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import java.util.List;
import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TraineeDaoImplTest {

    private final SessionFactory sessionFactory = mock(SessionFactory.class);
    private final Session session = mock(Session.class);
    private TraineeDaoImpl dao;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        dao = new TraineeDaoImpl(sessionFactory);
    }

    @Test
    void findByUsernameReturnsMatchedEntity() {
        @SuppressWarnings("unchecked")
        final Query<Trainee> query = (Query<Trainee>) mock(Query.class);
        final var trainee = new Trainee();
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.setParameter("username", "john.smith")).thenReturn(query);
        when(query.uniqueResultOptional()).thenReturn(Optional.of(trainee));

        final var result = dao.findByUsername("john.smith");

        assertTrue(result.isPresent());
        assertSame(trainee, result.orElseThrow());
        verify(query).setParameter("username", "john.smith");
    }

    @Test
    void findNotAssignedTrainersReturnsQueryResult() {
        @SuppressWarnings("unchecked")
        final Query<Trainer> query = (Query<Trainer>) mock(Query.class);
        final var trainer = new Trainer();
        when(session.createQuery(anyString(), eq(Trainer.class))).thenReturn(query);
        when(query.setParameter("username", "john.smith")).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(trainer));

        final var result = dao.findNotAssignedTrainers("john.smith");

        assertEquals(1, result.size());
        assertSame(trainer, result.getFirst());
        verify(query).setParameter("username", "john.smith");
        final var queryCaptor = ArgumentCaptor.forClass(String.class);
        verify(session).createQuery(queryCaptor.capture(), eq(Trainer.class));
        assertTrue(queryCaptor.getValue().contains("tr.user.active = true"));
    }
}
