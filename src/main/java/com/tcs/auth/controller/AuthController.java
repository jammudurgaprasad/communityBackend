package com.tcs.auth.controller;

import com.tcs.auth.dto.LoginRequest;
import com.tcs.auth.dto.LoginResponse;
import com.tcs.auth.service.AuthService;
import com.tcs.common.ApiResponse;
import com.tcs.organization.dto.OrganizationRegisterRequest;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.security.CurrentUser;
import com.tcs.user.dto.UserRegisterRequest;
import com.tcs.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Login successful", authService.login(req)));
    }

    @PostMapping(value = "/register/citizen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserResponse>> registerCitizen(
            UserRegisterRequest req,
            @RequestParam(value = "profile_pic", required = false) MultipartFile profilePic) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account created successfully",
                        authService.registerCitizen(req, profilePic)));
    }

    @PostMapping(value = "/register/citizen", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<UserResponse>> registerCitizenJson(@RequestBody UserRegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account created successfully",
                        authService.registerCitizen(req, null)));
    }

    @PostMapping(value = "/register/organization", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<OrganizationResponse>> registerOrganization(
            OrganizationRegisterRequest req,
            @RequestParam(value = "profile_pic", required = false) MultipartFile profilePic,
            @RequestParam(value = "supporting_doc", required = false) MultipartFile supportingDoc) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Organization registered and pending verification",
                        authService.registerOrganization(req, profilePic, supportingDoc)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me() {
        return ResponseEntity.ok(ApiResponse.ok("Current session",
                authService.currentSession(CurrentUser.getId(), CurrentUser.getRole())));
    }
}
