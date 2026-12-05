package com.myname.backend.controller;

import com.myname.backend.dto.ReportResponse;
import com.myname.backend.service.ReportService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Admin and Head of Department (SecurityConfig: /api/reports/** requires ADMIN or HOD). */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** period = daily | weekly | monthly | yearly. departmentId is only used by admins. */
    @GetMapping("/stock")
    public ReportResponse stock(@RequestParam(defaultValue = "daily") String period,
                                @RequestParam(required = false) Long departmentId,
                                Authentication authentication) {
        return reportService.stockReport(authentication.getName(), period, departmentId);
    }
}
