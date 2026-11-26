package com.tcs.security.repository;

import com.tcs.common.IdGenerator;
import com.tcs.security.entity.SecurityAuditToken;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SecurityAuditRepository {
    private final Map<Long, SecurityAuditToken> store = new ConcurrentHashMap<>();
    private final IdGenerator idGen = new IdGenerator(0);

    public SecurityAuditToken save(SecurityAuditToken token) {
        if (token.getId() == null) {
            token.setId(idGen.nextId());
        }
        store.put(token.getId(), token);
        return token;
    }

    public List<SecurityAuditToken> findAll() {
        return new ArrayList<>(store.values());
    }
}
