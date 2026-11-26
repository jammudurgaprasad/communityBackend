package com.tcs.organization.dto;

import java.time.LocalDate;

public class OrganizationRegisterRequest {
    private String organization_name;
    private String registration_number;
    private LocalDate start_date;
    private String organization_address;
    private String state;
    private String pincode;
    private String website_url;
    private String email_id;
    private String phone_no;
    private String password;
    private String description;
    private String organization_type;

    public String getOrganization_name() { return organization_name; }
    public void setOrganization_name(String organization_name) { this.organization_name = organization_name; }
    public String getRegistration_number() { return registration_number; }
    public void setRegistration_number(String registration_number) { this.registration_number = registration_number; }
    public LocalDate getStart_date() { return start_date; }
    public void setStart_date(LocalDate start_date) { this.start_date = start_date; }
    public String getOrganization_address() { return organization_address; }
    public void setOrganization_address(String organization_address) { this.organization_address = organization_address; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getWebsite_url() { return website_url; }
    public void setWebsite_url(String website_url) { this.website_url = website_url; }
    public String getEmail_id() { return email_id; }
    public void setEmail_id(String email_id) { this.email_id = email_id; }
    public String getPhone_no() { return phone_no; }
    public void setPhone_no(String phone_no) { this.phone_no = phone_no; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrganization_type() { return organization_type; }
    public void setOrganization_type(String organization_type) { this.organization_type = organization_type; }
}
