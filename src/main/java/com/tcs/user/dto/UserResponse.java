package com.tcs.user.dto;

import java.time.LocalDateTime;

/**
 * JSON view of a user. Field names intentionally use snake_case so that the
 * Angular client can consume the payload without an extra mapping layer.
 */
public class UserResponse {
    private Long id;
    private String first_name;
    private String last_name;
    private String email_id;
    private String phone_number;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String profile_pic;
    private String role;
    private String account_status;
    private String bio;
    private String interests;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirst_name() { return first_name; }
    public void setFirst_name(String first_name) { this.first_name = first_name; }
    public String getLast_name() { return last_name; }
    public void setLast_name(String last_name) { this.last_name = last_name; }
    public String getEmail_id() { return email_id; }
    public void setEmail_id(String email_id) { this.email_id = email_id; }
    public String getPhone_number() { return phone_number; }
    public void setPhone_number(String phone_number) { this.phone_number = phone_number; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getProfile_pic() { return profile_pic; }
    public void setProfile_pic(String profile_pic) { this.profile_pic = profile_pic; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getAccount_status() { return account_status; }
    public void setAccount_status(String account_status) { this.account_status = account_status; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }
}
