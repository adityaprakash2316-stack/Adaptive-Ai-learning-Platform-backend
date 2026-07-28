package com.smart.tutor.pipeline.validation;

import com.smart.tutor.pipeline.exception.PipelineValidationException;
import com.smart.tutor.pipeline.metadata.PipelineCapability;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CompatibilityValidator {

    public void validateCompatible(Set<PipelineCapability> declaredCapabilities, PipelineCapability requiredCapability) {
        if (!declaredCapabilities.contains(requiredCapability)) {
            throw new PipelineValidationException("Pipeline does not support required capability: " + requiredCapability);
        }
    }
}
