package com.tcs.organizerverification.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class VerificationResponse {
    private Long id;
    private Long user_id;
    private Long organization_id;
    private String user_name;
    private String user_email;
    private String organization_name;
    private String organization_description;
    private String organization_type;
    private String contact_email;
    private String contact_phone;
    private String website_url;
    private String remarks;
    private String supporting_doc_name;
    private String verification_status;
    private String verified_by_admin;
    private LocalDate verification_date;
    private LocalDate application_date;
    private LocalDateTime created_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUser_id() { return user_id; }
    public void setUser_id(Long user_id) { this.user_id = user_id; }
    public Long getOrganization_id() { return organization_id; }
    public void setOrganization_id(Long organization_id) { this.organization_id = organization_id; }
    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }
    public String getUser_email() { return user_email; }
    public void setUser_email(String user_email) { this.user_email = user_email; }
    public String getOrganization_name() { return organization_name; }
    public void setOrganization_name(String organization_name) { this.organization_name = organization_name; }
    public String getOrganization_description() { return organization_description; }
    public void setOrganization_description(String organization_description) { this.organization_description = organization_description; }
    public String getOrganization_type() { return organization_type; }
    public void setOrganization_type(String organization_type) { this.organization_type = organization_type; }
    public String getContact_email() { return contact_email; }
    public void setContact_email(String contact_email) { this.contact_email = contact_email; }
    public String getContact_phone() { return contact_phone; }
    public void setContact_phone(String contact_phone) { this.contact_phone = contact_phone; }
    public String getWebsite_url() { return website_url; }
    public void setWebsite_url(String website_url) { this.website_url = website_url; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getSupporting_doc_name() { return supporting_doc_name; }
    public void setSupporting_doc_name(String supporting_doc_name) { this.supporting_doc_name = supporting_doc_name; }
    public String getVerification_status() { return verification_status; }
    public void setVerification_status(String verification_status) { this.verification_status = verification_status; }
    public String getVerified_by_admin() { return verified_by_admin; }
    public void setVerified_by_admin(String verified_by_admin) { this.verified_by_admin = verified_by_admin; }
    public LocalDate getVerification_date() { return verification_date; }
    public void setVerification_date(LocalDate verification_date) { this.verification_date = verification_date; }
    public LocalDate getApplication_date() { return application_date; }
    public void setApplication_date(LocalDate application_date) { this.application_date = application_date; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
}
