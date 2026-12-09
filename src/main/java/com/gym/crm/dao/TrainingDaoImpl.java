package com.gym.crm.dao;

import com.gym.crm.model.Training;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class TrainingDaoImpl extends AbstractInMemoryDao<Training> implements TrainingDao {

    public TrainingDaoImpl(@Qualifier("trainingStorage") final Map<Long, Training> storage) {
        super(storage);
        log.debug("TrainingDaoImpl wired with storage 'trainingStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(final Training entity) {
        return entity.getId();
    }

    @Override
    protected void setId(final Training entity, final Long id) {
        entity.setId(id);
    }
}
