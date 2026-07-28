package com.smart.tutor.integration.assembler;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.gateway.dto.UnifiedApiResponse;
import org.springframework.stereotype.Component;

@Component
public class UnifiedResponseAssembler<T> implements ResponseAssembler<T> {

    @Override
    public UnifiedApiResponse<T> assemble(T data) {
        return UnifiedApiResponse.success(data, CorrelationIdHolder.getOrGenerate());
    }

    @Override
    public UnifiedApiResponse<T> assembleError(String code, String message) {
        return UnifiedApiResponse.error(code, message, CorrelationIdHolder.getOrGenerate());
    }
}
