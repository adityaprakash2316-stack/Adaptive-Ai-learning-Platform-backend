package com.smart.tutor.orchestration.dto;

import com.smart.tutor.diagnosis.dto.LearningDiagnosisDTO;
import com.smart.tutor.execution.dto.ExecutionDTO;
import com.smart.tutor.planning.dto.PlanningDTO;
import com.smart.tutor.reasoning.dto.ReasoningDTO;
import com.smart.tutor.strategy.dto.StrategyDTO;

import java.time.LocalDateTime;

/**
 * The full "what should this student do next, and why" answer for one
 * student, in one response -- every stage of the existing chapter pipeline
 * (Reasoning -&gt; Diagnosis -&gt; Strategy -&gt; Planning -&gt; Execution) run once,
 * back to back, and returned together instead of requiring five separate
 * calls to five separate controllers.
 *
 * This is composition only: every field here is exactly what {@code
 * ReasoningController}, {@code LearningDiagnosisController} (implicitly, via
 * {@code StrategyController}), {@code StrategyController}, {@code
 * PlanningController}, and {@code ExecutionController} already return on
 * their own -- nothing here recomputes or duplicates any of their logic.
 */
public class TutorPlanResponse {

    private Long studentId;
    private ReasoningDTO reasoning;
    private LearningDiagnosisDTO diagnosis;
    private StrategyDTO strategy;
    private PlanningDTO plan;
    private ExecutionDTO execution;
    private LocalDateTime generatedAt;

    public TutorPlanResponse() {}

    public TutorPlanResponse(Long studentId, ReasoningDTO reasoning, LearningDiagnosisDTO diagnosis,
                              StrategyDTO strategy, PlanningDTO plan, ExecutionDTO execution) {
        this.studentId = studentId;
        this.reasoning = reasoning;
        this.diagnosis = diagnosis;
        this.strategy = strategy;
        this.plan = plan;
        this.execution = execution;
        this.generatedAt = LocalDateTime.now();
    }

    public Long getStudentId() { return studentId; }
    public ReasoningDTO getReasoning() { return reasoning; }
    public LearningDiagnosisDTO getDiagnosis() { return diagnosis; }
    public StrategyDTO getStrategy() { return strategy; }
    public PlanningDTO getPlan() { return plan; }
    public ExecutionDTO getExecution() { return execution; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
}
