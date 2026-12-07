package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoImplTest {

    private Map<Long, Trainee> storage;
    private TraineeDaoImpl dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TraineeDaoImpl();
        dao.setStorage(storage);
    }

    @Test
    void saveAssignsSequentialIds() {
        final var a = dao.save(new Trainee());
        final var b = dao.save(new Trainee());
        assertEquals(1L, a.getUserId());
        assertEquals(2L, b.getUserId());
        assertEquals(2, storage.size());
    }

    @Test
    void idContinuesAfterPreloadedData() {
        final var existing = new Trainee();
        existing.setUserId(10L);
        storage.put(10L, existing);
        assertEquals(11L, dao.save(new Trainee()).getUserId());
    }

    @Test
    void saveWithExistingIdOverwrites() {
        final var t = dao.save(new Trainee());
        t.setAddress("New");
        dao.save(t);
        assertEquals(1, dao.findAll().size());
        assertEquals("New", dao.findById(t.getUserId()).orElseThrow().getAddress());
    }

    @Test
    void findAndDelete() {
        final var t = dao.save(new Trainee());
        assertTrue(dao.findById(t.getUserId()).isPresent());
        assertTrue(dao.findById(99L).isEmpty());
        assertTrue(dao.deleteById(t.getUserId()));
        assertFalse(dao.deleteById(t.getUserId()));
        assertTrue(dao.findAll().isEmpty());
    }
}
