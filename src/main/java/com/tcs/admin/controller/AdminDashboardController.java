package com.tcs.admin.controller;

import com.tcs.admin.dto.DashboardStatsResponse;
import com.tcs.admin.dto.EventStatsResponse;
import com.tcs.admin.entity.ActivityLog;
import com.tcs.admin.service.AdminDashboardService;
import com.tcs.common.ApiResponse;
import com.tcs.common.Role;
import com.tcs.report.dto.ReportResponse;
import com.tcs.report.service.ReportService;
import com.tcs.security.RequireRoles;
import com.tcs.user.dto.UserResponse;
import com.tcs.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequireRoles(Role.ADMIN)
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;
    private final UserService userService;
    private final ReportService reportService;

    public AdminDashboardController(AdminDashboardService dashboardService,
                                    UserService userService,
                                    ReportService reportService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.reportService = reportService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard statistics", dashboardService.getDashboardStats()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard statistics", dashboardService.getDashboardStats()));
    }

    @GetMapping("/event-stats")
    public ResponseEntity<ApiResponse<List<EventStatsResponse>>> getEventStats() {
        return ResponseEntity.ok(ApiResponse.ok("Event statistics", dashboardService.getEventStats()));
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<List<ActivityLog>>> getActivities() {
        return ResponseEntity.ok(ApiResponse.ok("Recent activities", dashboardService.getRecentActivities()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok("All users", userService.getAllUsers()));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(@PathVariable Long id,
                                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok("User status updated",
                userService.updateAccountStatus(id, body.get("account_status"))));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User account removed", null));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getAllReports() {
        return ResponseEntity.ok(ApiResponse.ok("All reports", reportService.getAllReports()));
    }
}
