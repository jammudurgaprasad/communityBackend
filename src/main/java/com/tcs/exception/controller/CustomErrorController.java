package com.tcs.exception.controller;

import com.tcs.common.ApiResponse;
import com.tcs.exception.entity.ErrorDetails;
import com.tcs.exception.service.ErrorLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/errors")
public class CustomErrorController {

    private final ErrorLogService errorLogService;

    public CustomErrorController(ErrorLogService errorLogService) {
        this.errorLogService = errorLogService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ErrorDetails>>> getRecentErrors() {
        return ResponseEntity.ok(ApiResponse.ok("Logged errors", errorLogService.getAllErrors()));
    }
}
