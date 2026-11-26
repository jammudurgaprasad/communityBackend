package com.tcs.admin.controller;

import com.tcs.admin.service.AdminOrganizationService;
import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.organization.dto.OrganizationRejectRequest;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.service.OrganizationService;
import com.tcs.security.RequireRoles;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/organizations")
@RequireRoles(Role.ADMIN)
public class AdminOrganizationController {

    private final AdminOrganizationService adminOrganizationService;
    private final OrganizationService organizationService;

    public AdminOrganizationController(AdminOrganizationService adminOrganizationService,
                                       OrganizationService organizationService) {
        this.adminOrganizationService = adminOrganizationService;
        this.organizationService = organizationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getAllOrganizations() {
        return ResponseEntity.ok(ApiResponse.ok("Organizations retrieved", adminOrganizationService.getAllOrganizations()));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<OrganizationResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organization approved successfully", adminOrganizationService.approveOrganization(id)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<OrganizationResponse>> reject(@PathVariable Long id, @RequestBody(required = false) OrganizationRejectRequest req) {
        String reason = req != null ? req.getRejectionRemarks() : "Verification criteria not met";
        return ResponseEntity.ok(ApiResponse.ok("Organization rejected", adminOrganizationService.rejectOrganization(id, reason)));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<OrganizationResponse>> verify(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String status = body.getOrDefault("status", "APPROVED");
        String reason = body.getOrDefault("reason", "");
        if ("APPROVED".equalsIgnoreCase(status) || "VERIFIED".equalsIgnoreCase(status)) {
            return ResponseEntity.ok(ApiResponse.ok("Organization approved", adminOrganizationService.approveOrganization(id)));
        } else {
            return ResponseEntity.ok(ApiResponse.ok("Organization rejected", adminOrganizationService.rejectOrganization(id, reason)));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.ok(ApiResponse.ok("Organization deleted and associated events cancelled", "DELETED"));
    }
}
