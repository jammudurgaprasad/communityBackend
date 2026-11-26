package com.tcs.service.controller;

import com.tcs.common.ApiResponse;
import com.tcs.service.entity.ServiceCategory;
import com.tcs.service.service.ServiceCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-categories")
public class ServiceCategoryController {

    private final ServiceCategoryService serviceCategoryService;

    public ServiceCategoryController(ServiceCategoryService serviceCategoryService) {
        this.serviceCategoryService = serviceCategoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("All service categories", serviceCategoryService.getAllCategories()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceCategory>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Service category", serviceCategoryService.getById(id)));
    }
}
