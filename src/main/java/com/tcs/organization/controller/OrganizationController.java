package com.tcs.organization.controller;

import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.organization.dto.OrganizationRegisterRequest;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.dto.OrganizationUpdateRequest;
import com.tcs.organization.service.OrganizationService;
import com.tcs.security.RequireRoles;
import com.tcs.user.dto.ChangePasswordRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<OrganizationResponse>> register(
            @RequestParam("organization_name") String organizationName,
            @RequestParam("registration_number") String registrationNumber,
            @RequestParam(value = "start_date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("organization_address") String organizationAddress,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam(value = "pincode", required = false) String pincode,
            @RequestParam(value = "website_url", required = false) String websiteUrl,
            @RequestParam("email_id") String emailId,
            @RequestParam("phone_no") String phoneNo,
            @RequestParam("password") String password,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "organization_type", required = false) String organizationType,
            @RequestParam(value = "profile_pic", required = false) MultipartFile profilePic,
            @RequestParam(value = "supporting_doc", required = false) MultipartFile supportingDoc) {

        OrganizationRegisterRequest req = new OrganizationRegisterRequest();
        req.setOrganization_name(organizationName);
        req.setRegistration_number(registrationNumber);
        req.setStart_date(startDate);
        req.setOrganization_address(organizationAddress);
        req.setState(state);
        req.setPincode(pincode);
        req.setWebsite_url(websiteUrl);
        req.setEmail_id(emailId);
        req.setPhone_no(phoneNo);
        req.setPassword(password);
        req.setDescription(description);
        req.setOrganization_type(organizationType);

        OrganizationResponse response = organizationService.registerOrganization(req, profilePic, supportingDoc);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Organization registered and pending verification", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getAllOrganizations(
            @RequestParam(value = "status", required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok("Organizations", organizationService.getAllOrganizations(status)));
    }

    @GetMapping("/verified")
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getVerifiedOrganizations() {
        return ResponseEntity.ok(ApiResponse.ok("Verified organizations", organizationService.getVerifiedOrganizations()));
    }

    @GetMapping("/me")
    @RequireRoles({Role.ORGANIZATION, Role.USER_ORGANIZER})
    public ResponseEntity<ApiResponse<OrganizationResponse>> getMyOrganization() {
        return ResponseEntity.ok(ApiResponse.ok("Organization profile", organizationService.getMyOrganization()));
    }

    @PutMapping("/me")
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<OrganizationResponse>> updateMyOrganization(@RequestBody OrganizationUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Organization updated",
                organizationService.updateOrganization(com.tcs.security.CurrentUser.getId(), req)));
    }

    @PostMapping("/me/profile-pic")
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<OrganizationResponse>> uploadMyProfilePic(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Profile picture uploaded",
                organizationService.uploadProfilePic(com.tcs.security.CurrentUser.getId(), file)));
    }

    @PutMapping("/me/password")
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody ChangePasswordRequest req) {
        organizationService.changePassword(com.tcs.security.CurrentUser.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully", null));
    }

    @PostMapping("/me/supporting-doc")
    @RequireRoles(Role.ORGANIZATION)
    public ResponseEntity<ApiResponse<OrganizationResponse>> uploadMySupportingDoc(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Supporting document uploaded",
                organizationService.uploadSupportingDoc(com.tcs.security.CurrentUser.getId(), file)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrganizationResponse>> getOrganizationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organization details", organizationService.getOrganizationById(id)));
    }

    @GetMapping("/{id}/supporting-doc")
    public ResponseEntity<byte[]> getSupportingDoc(@PathVariable Long id) {
        byte[] data = organizationService.getSupportingDocData(id);
        if (data == null || data.length == 0) return ResponseEntity.notFound().build();
        String mime = organizationService.getSupportingDocMimeType(id);
        String name = organizationService.getSupportingDocName(id);
        MediaType mediaType = mime != null ? MediaType.parseMediaType(mime) : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + (name != null ? name : "document") + "\"")
                .body(data);
    }

    @GetMapping("/{id}/profile-pic")
    public ResponseEntity<byte[]> getProfilePic(@PathVariable Long id) {
        byte[] data = organizationService.getProfilePicData(id);
        if (data == null || data.length == 0) return ResponseEntity.notFound().build();
        String mime = organizationService.getProfilePicMimeType(id);
        MediaType mediaType = mime != null ? MediaType.parseMediaType(mime) : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(data);
    }
}
