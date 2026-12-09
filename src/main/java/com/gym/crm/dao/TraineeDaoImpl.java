package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class TraineeDaoImpl extends AbstractInMemoryDao<Trainee> implements TraineeDao {

    public TraineeDaoImpl(@Qualifier("traineeStorage") final Map<Long, Trainee> storage) {
        super(storage);
        log.debug("TraineeDaoImpl wired with storage 'traineeStorage' ({} records)", storage.size());
    }

    @Override
    protected Long getId(final Trainee entity) {
        return entity.getUserId();
    }

    @Override
    protected void setId(final Trainee entity, final Long id) {
        entity.setUserId(id);
    }
}
