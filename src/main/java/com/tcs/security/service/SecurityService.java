package com.tcs.security.service;

import com.tcs.security.CurrentUser;
import com.tcs.security.entity.SecurityAuditToken;
import com.tcs.security.repository.SecurityAuditRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SecurityService {

    private final SecurityAuditRepository auditRepository;

    public SecurityService(SecurityAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void auditLogin(Long userId, String token, String role) {
        SecurityAuditToken audit = new SecurityAuditToken(null, userId, token, role,
                LocalDateTime.now(), LocalDateTime.now().plusDays(1));
        auditRepository.save(audit);
    }

    public String getCurrentUserRole() {
        return CurrentUser.getRole();
    }
}
