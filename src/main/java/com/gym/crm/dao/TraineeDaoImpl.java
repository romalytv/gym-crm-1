package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Slf4j
@Repository
public class TraineeDaoImpl extends AbstractInMemoryDao<Trainee> implements TraineeDao {

    @Autowired
    public void setStorage(@Qualifier("traineeStorage") Map<Long, Trainee> storage) {
        this.storage = storage;
        log.debug("TraineeDaoImpl wired with storage 'traineeStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(Trainee entity) {
        return entity.getUserId();
    }

    @Override
    protected void setId(Trainee entity, Long id) {
        entity.setUserId(id);
    }
}
