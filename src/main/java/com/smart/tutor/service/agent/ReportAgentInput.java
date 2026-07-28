package com.smart.tutor.service.agent;

import com.smart.tutor.dto.StudentDashboardResponse;

public record ReportAgentInput(
        String periodType, // WEEKLY, MONTHLY
        StudentDashboardResponse dashboard
) {}
