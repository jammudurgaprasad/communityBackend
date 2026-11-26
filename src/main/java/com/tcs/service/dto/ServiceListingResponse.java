package com.tcs.service.dto;

import com.tcs.organization.dto.OrganizationSummary;

import java.time.LocalDateTime;
import java.util.List;

public class ServiceListingResponse {
    private Long id;
    private String service_name;
    private String description;
    private String full_description;
    private String category;
    private String location;
    private String image_url;
    private List<String> supporting_information;
    private OrganizationSummary organization;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }
    public List<String> getSupporting_information() { return supporting_information; }
    public void setSupporting_information(List<String> supporting_information) { this.supporting_information = supporting_information; }
    public OrganizationSummary getOrganization() { return organization; }
    public void setOrganization(OrganizationSummary organization) { this.organization = organization; }
    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }
    public LocalDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(LocalDateTime updated_at) { this.updated_at = updated_at; }
}
