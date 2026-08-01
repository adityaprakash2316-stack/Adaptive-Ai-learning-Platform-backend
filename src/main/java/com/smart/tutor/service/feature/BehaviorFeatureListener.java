package com.smart.tutor.service.feature;

import com.smart.tutor.event.BehaviorLoggedEvent;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.prediction.PredictionResponse;
import com.smart.tutor.prediction.PredictionService;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.decisioncontext.DecisionContextService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BehaviorFeatureListener {

    private static final Logger log =
            LoggerFactory.getLogger(BehaviorFeatureListener.class);

    private final StudentBehaviorRepository behaviorRepository;
    private final FeatureExtractorService extractorService;
    private final FeatureStoreService featureStoreService;
    private final PredictionService predictionService;
    private final DecisionContextService decisionContextService;

    public BehaviorFeatureListener(
            StudentBehaviorRepository behaviorRepository,
            FeatureExtractorService extractorService,
            FeatureStoreService featureStoreService,
            PredictionService predictionService,
            DecisionContextService decisionContextService) {

        this.behaviorRepository = behaviorRepository;
        this.extractorService = extractorService;
        this.featureStoreService = featureStoreService;
        this.predictionService = predictionService;
        this.decisionContextService = decisionContextService;
    }

    /**
     * Best-effort, same as {@code TutoringService#ensureDecisionContextBuilt}
     * and {@code #buildTutorPlanContext}: this listener is registered as a
     * plain {@code @EventListener}, not {@code @Async}, so it runs
     * synchronously, inline, on whatever thread published
     * {@link BehaviorLoggedEvent} -- most notably {@code BehaviorLogger},
     * which can fire during a live tutoring turn. Before this try/catch
     * existed, any failure here (ml-engine down, a validation rejection, a
     * timeout) propagated straight out of this listener and back up through
     * the publisher, failing the *caller's* request for a reason that had
     * nothing to do with what the caller was actually doing -- e.g. a
     * student's `/api/tutoring/message` call failing with a 502/503 because
     * this best-effort feature/prediction bookkeeping step choked, even
     * though the tutor's actual LLM-generated reply had already been
     * computed successfully. Feature extraction, storage, prediction, and
     * decision-context building here are all secondary analytics/state that
     * should never be able to fail the primary request that triggered them.
     */
    @EventListener
    @Transactional
    public void onBehaviorLogged(BehaviorLoggedEvent event) {
        try {
            handle(event);
        } catch (RuntimeException ex) {
            log.warn("Could not process BehaviorLoggedEvent for behavior {}: {}",
                    event.behaviorId(), ex.getMessage());
        }
    }

    private void handle(BehaviorLoggedEvent event) {

        log.info("===== BehaviorLoggedEvent received =====");
        log.info("Behavior ID = {}", event.behaviorId());

        StudentBehavior behavior = behaviorRepository
                .findById(event.behaviorId())
                .orElse(null);

        if (behavior == null) {
            log.error("Behavior not found!");
            return;
        }

        log.info("Behavior found");

        FeatureVector vector = extractorService.extract(behavior);
        log.info("Feature extraction completed");

        featureStoreService.save(behavior, vector);
        log.info("FeatureStore saved");

        PredictionResponse prediction =
                predictionService.predict(
                        vector,
                        behavior.getSessionId(),
                        null
                );

        log.info("Prediction completed");

        if (behavior.getSessionId() != null) {
            log.info("Building DecisionContext");

            decisionContextService.buildAndValidate(
                    behavior.getStudentId(),
                    behavior.getSessionId(),
                    prediction
            );
        }
    }
}