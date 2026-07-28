package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PersonalizationManager {

    private final PersonalizationAnalyzer analyzer;

    public PersonalizationManager(PersonalizationAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public PersonalizationResult process(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
