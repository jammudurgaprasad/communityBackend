package com.tcs.auth.entity;

import java.time.LocalDateTime;

public class AuthSession {
    private Long id;
    private Long accountId;
    private String email;
    private String role;
    private String token;
    private LocalDateTime loginTime;
    private boolean active;

    public AuthSession() {
        this.loginTime = LocalDateTime.now();
        this.active = true;
    }

    public AuthSession(Long id, Long accountId, String email, String role, String token) {
        this.id = id;
        this.accountId = accountId;
        this.email = email;
        this.role = role;
        this.token = token;
        this.loginTime = LocalDateTime.now();
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
