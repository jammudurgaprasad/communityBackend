package com.tcs.organizers.controller;

import com.tcs.common.ApiResponse;
import com.tcs.organizers.entity.OrganizersEntity;
import com.tcs.organizers.service.OrganizersService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizers-records")
public class OrganizersController {

    private final OrganizersService organizersService;

    public OrganizersController(OrganizersService organizersService) {
        this.organizersService = organizersService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrganizersEntity>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("All organizers records", organizersService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrganizersEntity>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organizer record", organizersService.getById(id)));
    }
}
