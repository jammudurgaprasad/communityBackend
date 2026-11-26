package com.tcs.organization.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Organization {
    private Long id;
    private String organizationName;
    private String registrationNumber;
    private LocalDate startDate;
    private String organizationAddress;
    private String state;
    private String pincode;
    private String websiteUrl;
    private String emailId;
    private String phoneNo;
    private String password;
    private String description;
    private String organizationType;
    private byte[] supportingDocData;
    private String supportingDocMimeType;
    private String supportingDocName;
    private byte[] profilePicData;
    private String profilePicMimeType;
    private String verificationStatus; // PENDING, VERIFIED, UNVERIFIED
    private String rejectionReason;
    private Long verifiedByAdmin;
    private LocalDate verificationDate;
    private Long userId;
    private String organizationSource = "ORGANIZATION";
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Organization() {
        this.verificationStatus = "PENDING";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public String getOrganizationAddress() { return organizationAddress; }
    public void setOrganizationAddress(String organizationAddress) { this.organizationAddress = organizationAddress; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }
    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrganizationType() { return organizationType; }
    public void setOrganizationType(String organizationType) { this.organizationType = organizationType; }
    public byte[] getSupportingDocData() { return supportingDocData; }
    public void setSupportingDocData(byte[] supportingDocData) { this.supportingDocData = supportingDocData; }
    public String getSupportingDocMimeType() { return supportingDocMimeType; }
    public void setSupportingDocMimeType(String supportingDocMimeType) { this.supportingDocMimeType = supportingDocMimeType; }
    public String getSupportingDocName() { return supportingDocName; }
    public void setSupportingDocName(String supportingDocName) { this.supportingDocName = supportingDocName; }
    public byte[] getProfilePicData() { return profilePicData; }
    public void setProfilePicData(byte[] profilePicData) { this.profilePicData = profilePicData; }
    public String getProfilePicMimeType() { return profilePicMimeType; }
    public void setProfilePicMimeType(String profilePicMimeType) { this.profilePicMimeType = profilePicMimeType; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public Long getVerifiedByAdmin() { return verifiedByAdmin; }
    public void setVerifiedByAdmin(Long verifiedByAdmin) { this.verifiedByAdmin = verifiedByAdmin; }
    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOrganizationSource() { return organizationSource; }
    public void setOrganizationSource(String organizationSource) { this.organizationSource = organizationSource; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
