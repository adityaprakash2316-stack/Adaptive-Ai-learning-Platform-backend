package com.smart.tutor.reflection;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SelfReflectionEngine {

    private final SelfReflectionManager manager;

    public SelfReflectionEngine(SelfReflectionManager manager) {
        this.manager = manager;
    }

    public Outcome generate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");
        ReflectionResult result = manager.process(context);
        return new Outcome(result);
    }

    public record Outcome(ReflectionResult result) {
        public Outcome {
            Objects.requireNonNull(result, "result");
        }
    }
}
