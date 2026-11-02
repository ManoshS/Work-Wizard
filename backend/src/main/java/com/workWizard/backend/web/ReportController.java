package com.workWizard.backend.web;

import com.workWizard.backend.security.CurrentUser;
import com.workWizard.backend.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reports;
    private final CurrentUser currentUser;

    public ReportController(ReportService reports, CurrentUser currentUser) {
        this.reports = reports;
        this.currentUser = currentUser;
    }

    @GetMapping("/defects")
    public Map<String, Long> defects(@RequestParam(required = false) String groupBy,
                                     @RequestParam(required = false) Long component) {
        return reports.defectReport(currentUser.get(), groupBy, component);
    }
}
