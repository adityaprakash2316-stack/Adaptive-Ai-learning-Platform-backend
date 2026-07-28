package com.smart.tutor.controller;

import com.smart.tutor.decisionintelligence.Decision;
import com.smart.tutor.decisionintelligence.DecisionAuditService;
import com.smart.tutor.decisionintelligence.DecisionHistoryService;
import com.smart.tutor.decisionintelligence.DecisionIntelligenceDashboard;
import com.smart.tutor.decisionintelligence.DecisionIntelligenceDashboardService;
import com.smart.tutor.decisionintelligence.DecisionIntelligenceService;
import com.smart.tutor.decisionintelligence.ScenarioComparison;
import com.smart.tutor.decisionintelligence.ScenarioRequest;
import com.smart.tutor.model.DecisionAudit;
import com.smart.tutor.model.DecisionHistory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/decision/intelligence")
public class DecisionIntelligenceController {

    private final DecisionIntelligenceService service;
    private final DecisionHistoryService historyService;
    private final DecisionAuditService auditService;
    private final DecisionIntelligenceDashboardService dashboardService;

    public DecisionIntelligenceController(DecisionIntelligenceService service, DecisionHistoryService historyService,
                                           DecisionAuditService auditService,
                                           DecisionIntelligenceDashboardService dashboardService) {
        this.service = service;
        this.historyService = historyService;
        this.auditService = auditService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/decide/{studentId}")
    public Decision decide(@PathVariable Long studentId) {
        return service.decide(studentId);
    }

    @GetMapping("/decide/{studentId}/narrated")
    public Decision decideWithNarrative(@PathVariable Long studentId) {
        return service.withAiNarrative(service.decide(studentId));
    }

    @PostMapping("/decide/{studentId}/commit")
    public Decision commit(@PathVariable Long studentId) {
        return service.commit(studentId);
    }

    @PostMapping("/simulate/{studentId}")
    public Decision simulate(@PathVariable Long studentId, @RequestBody(required = false) Map<String, Double> factorOverrides) {
        return service.simulate(studentId, factorOverrides);
    }

    @PostMapping("/compare/{studentId}")
    public ScenarioComparison compare(@PathVariable Long studentId, @RequestBody List<ScenarioRequest> scenarios) {
        return service.compare(studentId, scenarios);
    }

    @GetMapping("/history/{studentId}")
    public List<DecisionHistory> history(@PathVariable Long studentId) {
        return historyService.forStudent(studentId);
    }

    @GetMapping("/audit")
    public List<DecisionAudit> audit(@RequestParam(required = false) Long studentId) {
        return studentId == null ? auditService.recent() : auditService.forStudent(studentId);
    }

    @GetMapping("/dashboard")
    public DecisionIntelligenceDashboard dashboard() {
        return dashboardService.build();
    }

    @DeleteMapping("/cache/{studentId}")
    public ResponseEntity<Void> evictCache(@PathVariable Long studentId) {
        service.evictCache(studentId);
        return ResponseEntity.noContent().build();
    }
}
