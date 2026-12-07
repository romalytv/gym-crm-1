package com.gym.crm.dao;

import com.gym.crm.model.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Slf4j
@Repository
public class TrainerDaoImpl extends AbstractInMemoryDao<Trainer> implements TrainerDao {

    @Autowired
    public void setStorage(@Qualifier("trainerStorage") Map<Long, Trainer> storage) {
        this.storage = storage;
        log.debug("TrainerDaoImpl wired with storage 'trainerStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(Trainer entity) {
        return entity.getUserId();
    }

    @Override
    protected void setId(Trainer entity, Long id) {
        entity.setUserId(id);
    }
}
