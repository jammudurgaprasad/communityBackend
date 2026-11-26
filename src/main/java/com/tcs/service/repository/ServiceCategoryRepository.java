package com.tcs.service.repository;

import com.tcs.common.IdGenerator;
import com.tcs.service.entity.ServiceCategory;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ServiceCategoryRepository {
    private final Map<Long, ServiceCategory> store = new ConcurrentHashMap<>();
    private final IdGenerator idGen = new IdGenerator(10);

    public ServiceCategory save(ServiceCategory cat) {
        if (cat.getId() == null) {
            cat.setId(idGen.nextId());
        }
        store.put(cat.getId(), cat);
        return cat;
    }

    public Optional<ServiceCategory> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<ServiceCategory> findAll() {
        return new ArrayList<>(store.values());
    }

    public long count() {
        return store.size();
    }
}
