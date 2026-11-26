package com.tcs.security;

public class CurrentUser {
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> emailHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> roleHolder = new ThreadLocal<>();

    public static void set(Long id, String email, String role) {
        userIdHolder.set(id);
        emailHolder.set(email);
        roleHolder.set(role);
    }

    public static Long getId() {
        return userIdHolder.get();
    }

    public static String getEmail() {
        return emailHolder.get();
    }

    public static String getRole() {
        return roleHolder.get();
    }

    public static void clear() {
        userIdHolder.remove();
        emailHolder.remove();
        roleHolder.remove();
    }
}
