package com.smart.tutor.educationalintelligence.validator;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Guards against silently combining educational intelligence from mismatched students -- for
 * example if a future refactor of an upstream engine ever passes the wrong id through. Every
 * upstream report/profile carries its own {@code studentId}; this validator checks all seven
 * agree with the id the context was built for before the factory is allowed to assemble a
 * profile.
 */
@Component
public class EducationalIntelligenceValidator {

    public void validate(EducationalIntelligenceContext context) {
        Objects.requireNonNull(context, "context");

        Map<String, Long> studentIdsBySource = new LinkedHashMap<>();
        studentIdsBySource.put("learningAnalytics", context.analyticsReport().studentId());
        studentIdsBySource.put("personalization", context.personalizationProfile().studentId());
        studentIdsBySource.put("knowledgeGap", context.knowledgeGapReport().studentId());
        studentIdsBySource.put("recommendation", context.recommendationResult().studentId());
        studentIdsBySource.put("difficulty", context.difficultyProfile().studentId());
        studentIdsBySource.put("learningPath", context.learningPathResult().studentId());
        studentIdsBySource.put("reflection", context.reflectionReport().studentId());

        studentIdsBySource.forEach((source, studentId) -> {
            if (!Objects.equals(studentId, context.studentId())) {
                throw new EducationalIntelligenceValidationException(context.studentId(),
                        "Upstream source '" + source + "' produced data for studentId=" + studentId
                                + " but the educational intelligence build was requested for studentId="
                                + context.studentId());
            }
        });
    }
}
