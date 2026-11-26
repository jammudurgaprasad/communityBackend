package com.tcs.service.service;

import com.tcs.common.Role;
import com.tcs.event.service.EventService;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ForbiddenException;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.security.CurrentUser;
import com.tcs.service.dto.ServiceListingRequest;
import com.tcs.service.dto.ServiceListingResponse;
import com.tcs.service.entity.ServiceListing;
import com.tcs.service.exception.ServiceCategoryNotFoundException;
import com.tcs.service.repository.ServiceListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceListingService {

    private final ServiceListingRepository serviceListingRepository;
    private final OrganizationRepository organizationRepository;
    private final EventService eventService;

    public ServiceListingService(ServiceListingRepository serviceListingRepository,
                                 OrganizationRepository organizationRepository,
                                 EventService eventService) {
        this.serviceListingRepository = serviceListingRepository;
        this.organizationRepository = organizationRepository;
        this.eventService = eventService;
    }

    public List<ServiceListingResponse> getAllServices(String category, String search) {
        return serviceListingRepository.findAll().stream()
                .filter(service -> category == null || category.isBlank() || category.equalsIgnoreCase(service.getCategory()))
                .filter(service -> {
                    if (search == null || search.isBlank()) return true;
                    String term = search.toLowerCase();
                    return contains(service.getServiceName(), term) || contains(service.getDescription(), term)
                            || contains(service.getLocation(), term) || contains(service.getCategory(), term);
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ServiceListingResponse getServiceById(Long id) {
        return toResponse(find(id));
    }

    public List<ServiceListingResponse> getMyServices() {
        String role = CurrentUser.getRole();
        if (Role.ADMIN.equalsIgnoreCase(role)) {
            return serviceListingRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
        }
        Long organizationId = CurrentUser.getId();
        if (!Role.ORGANIZATION.equalsIgnoreCase(role) || organizationId == null) {
            return new ArrayList<>();
        }
        return serviceListingRepository.findByOrganizationId(organizationId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceListingResponse createService(ServiceListingRequest req, MultipartFile image) {
        Long organizationId = CurrentUser.getId();
        if (!Role.ORGANIZATION.equalsIgnoreCase(CurrentUser.getRole()) || organizationId == null) {
            throw new ForbiddenException("Only organizations can publish service listings");
        }
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new BadRequestException("Organization account not found"));
        if (!"VERIFIED".equalsIgnoreCase(organization.getVerificationStatus())) {
            throw new ForbiddenException("Your organization must be verified before publishing services");
        }

        ServiceListing listing = new ServiceListing();
        listing.setOrganizationId(organizationId);
        apply(listing, req);
        applyImage(listing, image);
        return toResponse(serviceListingRepository.save(listing));
    }

    public ServiceListingResponse updateService(Long id, ServiceListingRequest req) {
        ServiceListing listing = find(id);
        assertOwner(listing);
        apply(listing, req);
        return toResponse(serviceListingRepository.save(listing));
    }

    public ServiceListingResponse uploadImage(Long id, MultipartFile file) {
        ServiceListing listing = find(id);
        assertOwner(listing);
        applyImage(listing, file);
        return toResponse(serviceListingRepository.save(listing));
    }

    public void deleteService(Long id) {
        ServiceListing listing = find(id);
        assertOwner(listing);
        serviceListingRepository.deleteById(id);
    }

    public byte[] getImageData(Long id) {
        return find(id).getImageData();
    }

    public String getImageMimeType(Long id) {
        return find(id).getImageMimeType();
    }

    private ServiceListing find(Long id) {
        return serviceListingRepository.findById(id)
                .orElseThrow(() -> new ServiceCategoryNotFoundException("Service listing not found with id: " + id));
    }

    private void assertOwner(ServiceListing listing) {
        if (Role.ADMIN.equalsIgnoreCase(CurrentUser.getRole())) return;
        if (!Role.ORGANIZATION.equalsIgnoreCase(CurrentUser.getRole())
                || !listing.getOrganizationId().equals(CurrentUser.getId())) {
            throw new ForbiddenException("You can only manage your own service listings");
        }
    }

    private void apply(ServiceListing listing, ServiceListingRequest req) {
        if (req.getService_name() != null) listing.setServiceName(req.getService_name().trim());
        if (req.getDescription() != null) listing.setDescription(req.getDescription());
        if (req.getFull_description() != null) listing.setFullDescription(req.getFull_description());
        else if (req.getDescription() != null && listing.getFullDescription() == null) {
            listing.setFullDescription(req.getDescription());
        }
        if (req.getCategory() != null) listing.setCategory(req.getCategory());
        if (req.getLocation() != null) listing.setLocation(req.getLocation());
        if (req.getSupporting_information() != null) listing.setSupportingInformation(req.getSupporting_information());
    }

    private void applyImage(ServiceListing listing, MultipartFile image) {
        if (image == null || image.isEmpty()) return;
        if (image.getSize() > 5L * 1024 * 1024) throw new BadRequestException("Service image must be 5 MB or smaller");
        try {
            listing.setImageData(image.getBytes());
            listing.setImageMimeType(image.getContentType());
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded service image");
        }
    }

    public ServiceListingResponse toResponse(ServiceListing listing) {
        ServiceListingResponse response = new ServiceListingResponse();
        response.setId(listing.getId());
        response.setService_name(listing.getServiceName());
        response.setDescription(listing.getDescription());
        response.setFull_description(listing.getFullDescription());
        response.setCategory(listing.getCategory());
        response.setLocation(listing.getLocation());
        response.setCreated_at(listing.getCreatedAt());
        response.setUpdated_at(listing.getUpdatedAt());
        if (listing.getImageData() != null && listing.getImageData().length > 0) {
            response.setImage_url("/api/services/" + listing.getId() + "/image");
        }
        String info = listing.getSupportingInformation();
        if (info != null && !info.isBlank()) {
            response.setSupporting_information(Arrays.stream(info.split("\\r?\\n|\\|"))
                    .map(String::trim).filter(value -> !value.isEmpty()).collect(Collectors.toList()));
        }
        if (listing.getOrganizationId() != null) {
            organizationRepository.findById(listing.getOrganizationId())
                    .ifPresent(organization -> response.setOrganization(eventService.toSummary(organization)));
        }
        return response;
    }

    private boolean contains(String value, String term) {
        return value != null && value.toLowerCase().contains(term);
    }
}
