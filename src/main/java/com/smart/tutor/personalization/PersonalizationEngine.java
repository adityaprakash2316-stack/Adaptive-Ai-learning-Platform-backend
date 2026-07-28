package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PersonalizationEngine {

    private final PersonalizationManager manager;

    public PersonalizationEngine(PersonalizationManager manager) {
        this.manager = manager;
    }

    public Outcome generate(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");
        PersonalizationResult result = manager.process(context);
        return new Outcome(result);
    }

    public record Outcome(PersonalizationResult result) {
        public Outcome {
            Objects.requireNonNull(result, "result");
        }
    }
}
