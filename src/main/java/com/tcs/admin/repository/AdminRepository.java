package com.tcs.admin.repository;

import com.tcs.admin.entity.Admin;
import com.tcs.common.IdGenerator;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AdminRepository {
    private final Map<Long, Admin> store = new ConcurrentHashMap<>();
    private final IdGenerator idGen = new IdGenerator(0);

    public Admin save(Admin admin) {
        if (admin.getId() == null) {
            admin.setId(idGen.nextId());
        }
        store.put(admin.getId(), admin);
        return admin;
    }

    public Optional<Admin> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Admin> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return store.values().stream()
                .filter(a -> email.equalsIgnoreCase(a.getEmail()))
                .findFirst();
    }

    public List<Admin> findAll() {
        return new ArrayList<>(store.values());
    }

    public long count() {
        return store.size();
    }
}
