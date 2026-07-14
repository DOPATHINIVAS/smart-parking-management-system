package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.DashboardStatsDTO;
import com.spms.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ADMIN-only, enforced in SecurityConfig (/api/dashboard/**)
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats retrieved", dashboardService.getStats()));
    }
}
