package com.smart.tutor.pipeline.validation;

import com.smart.tutor.pipeline.exception.PipelineValidationException;
import com.smart.tutor.pipeline.metadata.PipelineVersion;
import org.springframework.stereotype.Component;

@Component
public class PipelineVersionValidator {

    public void validate(PipelineVersion pipelineVersion) {
        if (pipelineVersion.deprecated()) {
            throw new PipelineValidationException("Pipeline version is deprecated: " + pipelineVersion.versionLabel());
        }
    }
}
