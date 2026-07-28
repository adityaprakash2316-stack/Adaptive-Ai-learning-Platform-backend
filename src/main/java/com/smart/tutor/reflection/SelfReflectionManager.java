package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SelfReflectionManager {

    private final SelfReflectionAnalyzer analyzer;

    public SelfReflectionManager(SelfReflectionAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public ReflectionResult process(ReflectionContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
