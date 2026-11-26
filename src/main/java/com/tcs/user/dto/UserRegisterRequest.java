package com.tcs.user.dto;

public class UserRegisterRequest {
    private String first_name;
    private String last_name;
    private String email_id;
    private String phone_number;
    private String password;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String role;

    public String getFirst_name() { return first_name; }
    public void setFirst_name(String first_name) { this.first_name = first_name; }
    public String getLast_name() { return last_name; }
    public void setLast_name(String last_name) { this.last_name = last_name; }
    public String getEmail_id() { return email_id; }
    public void setEmail_id(String email_id) { this.email_id = email_id; }
    public String getPhone_number() { return phone_number; }
    public void setPhone_number(String phone_number) { this.phone_number = phone_number; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
