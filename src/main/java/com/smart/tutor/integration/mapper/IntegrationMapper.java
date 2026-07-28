package com.smart.tutor.integration.mapper;

public interface IntegrationMapper<SOURCE, TARGET> {

    TARGET map(SOURCE source);
}
