package com.tcs.organization.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Organization payload consumed by the Angular client. Field names use
 * snake_case to match the frontend models exactly.
 */
public class OrganizationResponse {
    private Long id;
    private String organization_name;
    private String registration_number;
    private LocalDate start_date;
    private String organization_address;
    private String state;
    private String pincode;
    private String website_url;
    private String email_id;
    private String phone_no;
    private String description;
    private String organization_type;
    private Long user_id;
    private String organization_source;
    private String applicant_name;
    private String profile_pic;
    private String supporting_doc;
    private List<String> supporting_documents = new ArrayList<>();
    private String verification_status;
    private String verified_by_admin;
    private LocalDate verification_date;
    private String rejection_reason;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrganization_type() { return organization_type; }
    public void setOrganization_type(String organization_type) { this.organization_type = organization_type; }
    public Long getUser_id() { return user_id; }
    public void setUser_id(Long user_id) { this.user_id = user_id; }
    public String getOrganization_source() { return organization_source; }
    public void setOrganization_source(String organization_source) { this.organization_source = organization_source; }
    public String getApplicant_name() { return applicant_name; }
    public void setApplicant_name(String applicant_name) { this.applicant_name = applicant_name; }
    public String getProfile_pic() { return profile_pic; }
    public void setProfile_pic(String profile_pic) { this.profile_pic = profile_pic; }
    public String getSupporting_doc() { return supporting_doc; }
    public void setSupporting_doc(String supporting_doc) { this.supporting_doc = supporting_doc; }
    public List<String> getSupporting_documents() { return supporting_documents; }
    public void setSupporting_documents(List<String> supporting_documents) { this.supporting_documents = supporting_documents; }
    public String getVerification_status() { return verification_status; }
    public void setVerification_status(String verification_status) { this.verification_status = verification_status; }
    public String getVerified_by_admin() { return verified_by_admin; }
    public void setVerified_by_admin(String verified_by_admin) { this.verified_by_admin = verified_by_admin; }
    public LocalDate getVerification_date() { return verification_date; }
    public void setVerification_date(LocalDate verification_date) { this.verification_date = verification_date; }
    public String getRejection_reason() { return rejection_reason; }
    public void setRejection_reason(String rejection_reason) { this.rejection_reason = rejection_reason; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }
}
