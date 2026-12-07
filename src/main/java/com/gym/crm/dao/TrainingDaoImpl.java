package com.gym.crm.dao;

import com.gym.crm.dao.AbstractInMemoryDao;
import com.gym.crm.dao.TrainingDao;
import com.gym.crm.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Slf4j
@Repository
public class TrainingDaoImpl extends AbstractInMemoryDao<Training> implements TrainingDao {

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Long, Training> storage) {
        this.storage = storage;
        log.debug("TrainingDaoImpl wired with storage 'trainingStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(Training entity) {
        return entity.getId();
    }

    @Override
    protected void setId(Training entity, Long id) {
        entity.setId(id);
    }
}
