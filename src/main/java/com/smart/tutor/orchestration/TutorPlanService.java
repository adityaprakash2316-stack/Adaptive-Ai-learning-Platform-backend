package com.smart.tutor.orchestration;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.diagnosis.LearningDiagnosisMapper;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;
import com.smart.tutor.diagnosis.LearningDiagnosisService;
import com.smart.tutor.execution.ExecutionMapper;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionPlanService;
import com.smart.tutor.memory.StudentMemoryService;
import com.smart.tutor.memory.model.MemoryEventType;
import com.smart.tutor.orchestration.dto.TutorPlanResponse;
import com.smart.tutor.planning.ExecutionPlanningService;
import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningMapper;
import com.smart.tutor.reasoning.ReasoningMapper;
import com.smart.tutor.reasoning.ReasoningResult;
import com.smart.tutor.reasoning.ReasoningService;
import com.smart.tutor.strategy.StrategyMapper;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategySelectionService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Runs a student through the platform's existing decision-making pipeline
 * end to end in a single call: Reasoning -&gt; Learning Diagnosis -&gt; Strategy
 * Selection -&gt; Execution Planning -&gt; Execution Plan Generation.
 *
 * Every step below is exactly what {@code StrategyController#selectStrategyFor}
 * and {@code PlanningController#create}/{@code ExecutionController#generate}
 * already do internally -- this class only sequences the five existing,
 * independently-owned services one step further than any single controller
 * currently does on its own. It contains no reasoning, diagnosis, strategy,
 * planning, or execution logic of its own; each of those chapters' engines,
 * mappers, and audit/history/metrics side effects still run exactly as they
 * do when called individually through their own controllers.
 */
@Service
public class TutorPlanService {

    private final DecisionContextService decisionContextService;

    private final ReasoningService reasoningService;
    private final ReasoningMapper reasoningMapper;

    private final LearningDiagnosisService diagnosisService;
    private final LearningDiagnosisMapper diagnosisMapper;

    private final StrategySelectionService strategySelectionService;
    private final StrategyMapper strategyMapper;

    private final ExecutionPlanningService executionPlanningService;
    private final PlanningMapper planningMapper;

    private final ExecutionPlanService executionPlanService;
    private final ExecutionMapper executionMapper;

    private final StudentMemoryService memoryService;

    public TutorPlanService(
            DecisionContextService decisionContextService,
            ReasoningService reasoningService,
            ReasoningMapper reasoningMapper,
            LearningDiagnosisService diagnosisService,
            LearningDiagnosisMapper diagnosisMapper,
            StrategySelectionService strategySelectionService,
            StrategyMapper strategyMapper,
            ExecutionPlanningService executionPlanningService,
            PlanningMapper planningMapper,
            ExecutionPlanService executionPlanService,
            ExecutionMapper executionMapper,
            StudentMemoryService memoryService) {
        this.decisionContextService = decisionContextService;
        this.reasoningService = reasoningService;
        this.reasoningMapper = reasoningMapper;
        this.diagnosisService = diagnosisService;
        this.diagnosisMapper = diagnosisMapper;
        this.strategySelectionService = strategySelectionService;
        this.strategyMapper = strategyMapper;
        this.executionPlanningService = executionPlanningService;
        this.planningMapper = planningMapper;
        this.executionPlanService = executionPlanService;
        this.executionMapper = executionMapper;
        this.memoryService = memoryService;
    }

    /**
     * Empty when no DecisionContext has been built for this student yet in
     * this process -- mirrors every existing chapter controller's own
     * {@code latestContextForStudent}-driven 404 behavior, so the caller
     * (the controller) can respond the same way the individual chapter
     * controllers already do.
     */
    public Optional<TutorPlanResponse> buildPlan(Long studentId) {
        return decisionContextService.latestContextForStudent(studentId)
                .map(context -> runPipeline(studentId, context));
    }

    private TutorPlanResponse runPipeline(Long studentId, DecisionContext context) {
        ReasoningResult reasoningResult = reasoningService.analyze(context);
        LearningDiagnosisResult diagnosisResult = diagnosisService.diagnose(reasoningResult);
        StrategyResult strategyResult = strategySelectionService.select(diagnosisResult);
        PlanningBlueprint blueprint = executionPlanningService.plan(strategyResult);
        ExecutionPlan executionPlan = executionPlanService.generate(blueprint);

        memoryService.record(
                studentId,
                strategyResult.sessionId(),
                null,
                MemoryEventType.PLAN_GENERATED,
                "Selected strategy " + strategyResult.selectedStrategy() + ": " + strategyResult.selectionReason());

        return new TutorPlanResponse(
                studentId,
                reasoningMapper.toDto(reasoningResult),
                diagnosisMapper.toDto(diagnosisResult),
                strategyMapper.toDto(strategyResult),
                planningMapper.toDto(blueprint),
                executionMapper.toDto(executionPlan)
        );
    }
}
