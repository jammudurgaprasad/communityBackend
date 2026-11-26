package com.tcs.organization.dto;

import java.time.LocalDate;

/**
 * Compact organization representation embedded in event and service payloads.
 */
public class OrganizationSummary {
    private Long id;
    private String organization_name;
    private String organization_address;
    private String state;
    private String pincode;
    private String website_url;
    private String profile_pic;
    private String email_id;
    private String phone_no;
    private String verification_status;
    private String verified_by_admin;
    private LocalDate verification_date;
    private String description;
    private String organization_type;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrganization_name() { return organization_name; }
    public void setOrganization_name(String organization_name) { this.organization_name = organization_name; }
    public String getOrganization_address() { return organization_address; }
    public void setOrganization_address(String organization_address) { this.organization_address = organization_address; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getWebsite_url() { return website_url; }
    public void setWebsite_url(String website_url) { this.website_url = website_url; }
    public String getProfile_pic() { return profile_pic; }
    public void setProfile_pic(String profile_pic) { this.profile_pic = profile_pic; }
    public String getEmail_id() { return email_id; }
    public void setEmail_id(String email_id) { this.email_id = email_id; }
    public String getPhone_no() { return phone_no; }
    public void setPhone_no(String phone_no) { this.phone_no = phone_no; }
    public String getVerification_status() { return verification_status; }
    public void setVerification_status(String verification_status) { this.verification_status = verification_status; }
    public String getVerified_by_admin() { return verified_by_admin; }
    public void setVerified_by_admin(String verified_by_admin) { this.verified_by_admin = verified_by_admin; }
    public LocalDate getVerification_date() { return verification_date; }
    public void setVerification_date(LocalDate verification_date) { this.verification_date = verification_date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrganization_type() { return organization_type; }
    public void setOrganization_type(String organization_type) { this.organization_type = organization_type; }
}
