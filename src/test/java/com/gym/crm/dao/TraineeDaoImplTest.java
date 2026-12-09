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
        dao = new TraineeDaoImpl(storage);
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
    void saveAssignsNextIdWhenStorageHasExistingEntries() {
        final var existing = new Trainee();
        existing.setUserId(10L);
        storage.put(10L, existing);
        final var created = dao.save(new Trainee());
        assertEquals(1L, created.getUserId());
        assertEquals(2, storage.size());
    }

    @Test
    void saveWithExistingIdOverwrites() {
        final var created = dao.save(new Trainee());
        created.setAddress("New");
        final var updated = dao.save(created);
        assertEquals(1, dao.findAll().size());
        assertEquals("New", dao.findById(updated.getUserId()).orElseThrow().getAddress());
    }

    @Test
    void findByIdAndFindAllReturnStoredEntities() {
        final var t = dao.save(new Trainee());
        assertTrue(dao.findById(t.getUserId()).isPresent());
        assertTrue(dao.findById(99L).isEmpty());
        assertEquals(1, dao.findAll().size());
    }

    @Test
    void deleteByIdRemovesEntityAndReturnsStatus() {
        final var t = dao.save(new Trainee());
        assertTrue(dao.deleteById(t.getUserId()));
        assertFalse(dao.deleteById(t.getUserId()));
        assertTrue(dao.findAll().isEmpty());
    }
}
