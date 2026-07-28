package com.smart.tutor.prediction;

public record PredictionErrorResponse(String errorCode, String message) {

    public static PredictionErrorResponse of(String errorCode, String message) {
        return new PredictionErrorResponse(errorCode, message);
    }
}
