package com.tcs.organizerverification.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrganizerVerification {
    private Long id;
    private Long userId;
    private String organizationName;
    private String organizationDescription;
    private String organizationType;
    private String contactEmail;
    private String contactPhone;
    private String websiteUrl;
    private String remarks;
    private String verificationStatus; // PENDING, APPROVED, REJECTED
    private byte[] supportingDoc;
    private String supportingDocName;
    private String supportingDocMimeType;
    private Long verifiedByAdmin;
    private LocalDate verificationDate;
    private LocalDate applicationDate;
    private LocalDateTime createdAt;

    public OrganizerVerification() {
        this.applicationDate = LocalDate.now();
        this.createdAt = LocalDateTime.now();
        this.verificationStatus = "PENDING";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public String getOrganizationDescription() { return organizationDescription; }
    public void setOrganizationDescription(String organizationDescription) { this.organizationDescription = organizationDescription; }
    public String getOrganizationType() { return organizationType; }
    public void setOrganizationType(String organizationType) { this.organizationType = organizationType; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public byte[] getSupportingDoc() { return supportingDoc; }
    public void setSupportingDoc(byte[] supportingDoc) { this.supportingDoc = supportingDoc; }
    public String getSupportingDocName() { return supportingDocName; }
    public void setSupportingDocName(String supportingDocName) { this.supportingDocName = supportingDocName; }
    public String getSupportingDocMimeType() { return supportingDocMimeType; }
    public void setSupportingDocMimeType(String supportingDocMimeType) { this.supportingDocMimeType = supportingDocMimeType; }
    public Long getVerifiedByAdmin() { return verifiedByAdmin; }
    public void setVerifiedByAdmin(Long verifiedByAdmin) { this.verifiedByAdmin = verifiedByAdmin; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
