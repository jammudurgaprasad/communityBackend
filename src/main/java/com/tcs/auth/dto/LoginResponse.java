package com.tcs.auth.dto;

public class LoginResponse {
    private String token;
    private Long id;
    private String name;
    private String email;
    private String role;
    private String profile_pic;

    public LoginResponse() {}

    public LoginResponse(String token, Long id, String name, String email, String role, String profilePic) {
        this.token = token;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.profile_pic = profilePic;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getProfile_pic() { return profile_pic; }
    public void setProfile_pic(String profile_pic) { this.profile_pic = profile_pic; }
}
