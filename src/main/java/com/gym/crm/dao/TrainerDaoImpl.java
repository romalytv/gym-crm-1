package com.gym.crm.dao;

import com.gym.crm.model.Trainer;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class TrainerDaoImpl extends AbstractInMemoryDao<Trainer> implements TrainerDao {

    public TrainerDaoImpl(@Qualifier("trainerStorage") final Map<Long, Trainer> storage) {
        super(storage);
        log.debug("TrainerDaoImpl wired with storage 'trainerStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(final Trainer entity) {
        return entity.getUserId();
    }

    @Override
    protected void setId(final Trainer entity, final Long id) {
        entity.setUserId(id);
    }
}
