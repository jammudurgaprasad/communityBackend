package com.tcs.organizerverification.dto;

import java.util.ArrayList;
import java.util.List;

public class VerificationApplyRequest {
    private String organization_name;
    private String organization_description;
    private String organization_type;
    private String contact_email;
    private String contact_phone;
    private String website_url;
    private String remarks;
    private List<String> documents = new ArrayList<>();
    private Boolean consent;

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
    public List<String> getDocuments() { return documents; }
    public void setDocuments(List<String> documents) { this.documents = documents; }
    public Boolean getConsent() { return consent; }
    public void setConsent(Boolean consent) { this.consent = consent; }
}
