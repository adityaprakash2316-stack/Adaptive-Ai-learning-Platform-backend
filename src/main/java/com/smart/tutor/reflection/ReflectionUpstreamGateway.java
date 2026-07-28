package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Component
public class ReflectionUpstreamGateway {

    private static final String INSTANCE_NAME = "reflectionUpstream";

    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final RecommendationService recommendationService;
    private final KnowledgeGapService knowledgeGapService;
    private final DifficultyAdaptationService difficultyAdaptationService;
    private final GoalLearningPathService learningPathService;
    private final Executor executor;

    public ReflectionUpstreamGateway(LearningAnalyticsService analyticsService,
                                      PersonalizationService personalizationService,
                                      RecommendationService recommendationService,
                                      KnowledgeGapService knowledgeGapService,
                                      DifficultyAdaptationService difficultyAdaptationService,
                                      GoalLearningPathService learningPathService,
                                      @Qualifier("reflectionUpstreamExecutor") Executor executor) {
        this.analyticsService = analyticsService;
        this.personalizationService = personalizationService;
        this.recommendationService = recommendationService;
        this.knowledgeGapService = knowledgeGapService;
        this.difficultyAdaptationService = difficultyAdaptationService;
        this.learningPathService = learningPathService;
        this.executor = executor;
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "analyticsFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<LearningAnalyticsReport> analyticsPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> analyticsService.preview(studentId), executor);
    }

    private CompletableFuture<LearningAnalyticsReport> analyticsFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("analytics", studentId, cause));
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "personalizationFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<PersonalizationProfile> personalizationPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> personalizationService.preview(studentId), executor);
    }

    private CompletableFuture<PersonalizationProfile> personalizationFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("personalization", studentId, cause));
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "recommendationFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<RecommendationResult> recommendationPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> recommendationService.preview(studentId), executor);
    }

    private CompletableFuture<RecommendationResult> recommendationFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("recommendation", studentId, cause));
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "knowledgeGapFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<KnowledgeGapReport> knowledgeGapPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> knowledgeGapService.preview(studentId), executor);
    }

    private CompletableFuture<KnowledgeGapReport> knowledgeGapFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("knowledgeGap", studentId, cause));
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "difficultyFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<DifficultyProfile> difficultyPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> difficultyAdaptationService.preview(studentId), executor);
    }

    private CompletableFuture<DifficultyProfile> difficultyFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("difficulty", studentId, cause));
    }

    @TimeLimiter(name = INSTANCE_NAME)
    @CircuitBreaker(name = INSTANCE_NAME, fallbackMethod = "learningPathFallback")
    @Retry(name = INSTANCE_NAME)
    public CompletableFuture<LearningPathResult> learningPathPreview(Long studentId) {
        return CompletableFuture.supplyAsync(() -> learningPathService.preview(studentId), executor);
    }

    private CompletableFuture<LearningPathResult> learningPathFallback(Long studentId, Throwable cause) {
        return CompletableFuture.failedFuture(
                new ReflectionUpstreamUnavailableException("learningPath", studentId, cause));
    }
}
