package com.tcs.admin.controller;

import com.tcs.admin.service.AdminOrganizationService;
import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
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
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getAllOrganizations(
            @RequestParam(value = "status", required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok("Organizations retrieved",
                adminOrganizationService.getAllOrganizations(status)));
    }

    @PutMapping("/{id}/verification")
    public ResponseEntity<ApiResponse<OrganizationResponse>> updateVerification(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok("Organization verification updated",
                adminOrganizationService.updateVerification(id, body.get("status"), body.get("reason"))));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<OrganizationResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organization approved",
                adminOrganizationService.approveOrganization(id)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<OrganizationResponse>> reject(
            @PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null
                ? (body.getOrDefault("reason", body.getOrDefault("rejection_remarks", "Verification criteria not met")))
                : "Verification criteria not met";
        return ResponseEntity.ok(ApiResponse.ok("Organization rejected",
                adminOrganizationService.rejectOrganization(id, reason)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.ok(ApiResponse.ok(
                "Organization deleted and associated events cancelled", "DELETED"));
    }
}
