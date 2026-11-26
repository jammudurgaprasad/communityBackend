package com.tcs.auth.repository;

import com.tcs.auth.entity.AuthSession;
import com.tcs.common.IdGenerator;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AuthSessionRepository {
    private final Map<Long, AuthSession> store = new ConcurrentHashMap<>();
    private final IdGenerator idGen = new IdGenerator(0);

    public AuthSession save(AuthSession session) {
        if (session.getId() == null) {
            session.setId(idGen.nextId());
        }
        store.put(session.getId(), session);
        return session;
    }

    public Optional<AuthSession> findByToken(String token) {
        return store.values().stream()
                .filter(s -> s.getToken().equals(token) && s.isActive())
                .findFirst();
    }
}
