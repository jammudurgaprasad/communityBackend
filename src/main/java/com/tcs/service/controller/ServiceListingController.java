package com.tcs.service.controller;

import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.security.RequireRoles;
import com.tcs.service.dto.ServiceListingRequest;
import com.tcs.service.dto.ServiceListingResponse;
import com.tcs.service.service.ServiceListingService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceListingController {

    private final ServiceListingService serviceListingService;

    public ServiceListingController(ServiceListingService serviceListingService) {
        this.serviceListingService = serviceListingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceListingResponse>>> getAllServices(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "search", required = false) String search) {
        return ResponseEntity.ok(ApiResponse.ok("Services",
                serviceListingService.getAllServices(category, search)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ServiceListingResponse>>> getMyServices() {
        return ResponseEntity.ok(ApiResponse.ok("My services", serviceListingService.getMyServices()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceListingResponse>> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Service details", serviceListingService.getServiceById(id)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<ServiceListingResponse>> createService(
            @RequestParam("service_name") String serviceName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "full_description", required = false) String fullDescription,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "supporting_information", required = false) String supportingInformation,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        ServiceListingRequest req = new ServiceListingRequest();
        req.setService_name(serviceName);
        req.setDescription(description);
        req.setFull_description(fullDescription);
        req.setCategory(category);
        req.setLocation(location);
        req.setSupporting_information(supportingInformation);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Service listed", serviceListingService.createService(req, image)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<ServiceListingResponse>> createServiceJson(@RequestBody ServiceListingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Service listed", serviceListingService.createService(req, null)));
    }

    @PutMapping("/{id}")
    @RequireRoles({Role.ORGANIZATION, Role.ADMIN})
    public ResponseEntity<ApiResponse<ServiceListingResponse>> updateService(@PathVariable Long id,
                                                                            @RequestBody ServiceListingRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Service updated", serviceListingService.updateService(id, req)));
    }

    @DeleteMapping("/{id}")
    @RequireRoles({Role.ORGANIZATION, Role.ADMIN})
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable Long id) {
        serviceListingService.deleteService(id);
        return ResponseEntity.ok(ApiResponse.ok("Service removed", null));
    }

    @PostMapping("/{id}/image")
    @RequireRoles({Role.ORGANIZATION, Role.ADMIN})
    public ResponseEntity<ApiResponse<ServiceListingResponse>> uploadImage(@PathVariable Long id,
                                                                          @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Service image updated", serviceListingService.uploadImage(id, file)));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        byte[] data = serviceListingService.getImageData(id);
        if (data == null || data.length == 0) return ResponseEntity.notFound().build();
        String mime = serviceListingService.getImageMimeType(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mime != null ? mime : "image/jpeg")
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(data);
    }
}
