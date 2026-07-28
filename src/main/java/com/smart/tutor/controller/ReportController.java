package com.smart.tutor.controller;

import com.smart.tutor.dto.ProgressReportResponse;
import com.smart.tutor.service.ReportService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/student/{studentId}")
    public ProgressReportResponse report(@PathVariable Long studentId,
                                          @RequestParam(defaultValue = "WEEKLY") String periodType) {
        return reportService.generate(studentId, periodType.toUpperCase());
    }
}
