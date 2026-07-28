package com.smart.tutor.integration.adapter;

public interface ServiceAdapter<REQUEST, RESPONSE> {

    RESPONSE call(REQUEST request);
}
