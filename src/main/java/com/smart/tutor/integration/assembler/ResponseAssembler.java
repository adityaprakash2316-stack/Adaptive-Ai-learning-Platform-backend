package com.smart.tutor.integration.assembler;

import com.smart.tutor.integration.gateway.dto.UnifiedApiResponse;

public interface ResponseAssembler<T> {

    UnifiedApiResponse<T> assemble(T data);

    UnifiedApiResponse<T> assembleError(String code, String message);
}
