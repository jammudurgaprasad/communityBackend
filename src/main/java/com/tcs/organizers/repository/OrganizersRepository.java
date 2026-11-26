package com.tcs.organizers.repository;

import com.tcs.common.IdGenerator;
import com.tcs.organizers.entity.OrganizersEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class OrganizersRepository {
    private final Map<Long, OrganizersEntity> store = new ConcurrentHashMap<>();
    private final IdGenerator idGen = new IdGenerator(0);

    public OrganizersEntity save(OrganizersEntity entity) {
        if (entity.getId() == null) {
            entity.setId(idGen.nextId());
        }
        store.put(entity.getId(), entity);
        return entity;
    }

    public Optional<OrganizersEntity> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<OrganizersEntity> findAll() {
        return new ArrayList<>(store.values());
    }
}
