package com.tcs.service.dto;

public class ServiceListingRequest {
    private String service_name;
    private String description;
    private String full_description;
    private String category;
    private String location;
    private String supporting_information;

    public String getService_name() { return service_name; }
    public void setService_name(String service_name) { this.service_name = service_name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFull_description() { return full_description; }
    public void setFull_description(String full_description) { this.full_description = full_description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSupporting_information() { return supporting_information; }
    public void setSupporting_information(String supporting_information) { this.supporting_information = supporting_information; }
}
