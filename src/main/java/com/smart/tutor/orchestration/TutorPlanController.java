package com.smart.tutor.orchestration;

import com.smart.tutor.orchestration.dto.TutorPlanRequest;
import com.smart.tutor.orchestration.dto.TutorPlanResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * No business logic here -- same rule every controller in this codebase
 * follows. {@code POST /select-plan} hands the request straight to {@link
 * TutorPlanService}, which is the only place the Reasoning -&gt; Diagnosis -&gt;
 * Strategy -&gt; Planning -&gt; Execution sequencing lives.
 *
 * Exists because getting a student a full plan today means calling {@code
 * /api/v1/reasoning/analyze}, {@code /api/v1/strategy/select}, {@code
 * /api/v1/planning/create}, and {@code /api/v1/execution/generate} as four
 * separate requests, manually threading each stage's own DTO fields into
 * the next request body by hand. This endpoint does the same five-stage
 * pipeline in one call, returning every stage's output together. The four
 * individual endpoints are unchanged and still work exactly as before for
 * callers that want just one stage.
 */
@RestController
@RequestMapping("/api/v1/tutor-plan")
@CrossOrigin(origins = "*")
public class TutorPlanController {

    private final TutorPlanService tutorPlanService;

    public TutorPlanController(TutorPlanService tutorPlanService) {
        this.tutorPlanService = tutorPlanService;
    }

    /** 404 if no DecisionContext has been built for this student yet in this process --
     * matches every existing chapter controller's own not-found behavior. */
    @PostMapping
    public ResponseEntity<TutorPlanResponse> selectPlan(@Valid @RequestBody TutorPlanRequest request) {
        return tutorPlanService.buildPlan(request.getStudentId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
