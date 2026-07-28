package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SelfReflectionAnalyzer {

    private final DecisionEvaluator decisionEvaluator;

    public SelfReflectionAnalyzer(DecisionEvaluator decisionEvaluator) {
        this.decisionEvaluator = decisionEvaluator;
    }

    public ReflectionResult analyze(ReflectionContext context) {
        Objects.requireNonNull(context, "context");
        return decisionEvaluator.evaluate(context);
    }
}
