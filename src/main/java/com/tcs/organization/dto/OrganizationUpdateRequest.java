package com.tcs.organization.dto;

public class OrganizationUpdateRequest {
    private String organization_name;
    private String organization_address;
    private String state;
    private String pincode;
    private String website_url;
    private String phone_no;
    private String description;
    private String organization_type;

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
    public String getPhone_no() { return phone_no; }
    public void setPhone_no(String phone_no) { this.phone_no = phone_no; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrganization_type() { return organization_type; }
    public void setOrganization_type(String organization_type) { this.organization_type = organization_type; }
}
