package com.tcs.security.controller;

import com.tcs.common.ApiResponse;
import com.tcs.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/security")
public class SecurityCheckController {

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMe() {
        Map<String, Object> details = new HashMap<>();
        details.put("id", CurrentUser.getId());
        details.put("email", CurrentUser.getEmail());
        details.put("role", CurrentUser.getRole());
        return ResponseEntity.ok(ApiResponse.ok("Current user security context", details));
    }
}
