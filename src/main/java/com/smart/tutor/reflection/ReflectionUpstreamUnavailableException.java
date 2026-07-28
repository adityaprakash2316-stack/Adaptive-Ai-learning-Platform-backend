package com.smart.tutor.reflection;

public class ReflectionUpstreamUnavailableException extends RuntimeException {

    private final String upstreamEngine;
    private final Long studentId;

    public ReflectionUpstreamUnavailableException(String upstreamEngine, Long studentId, Throwable cause) {
        super("Reflection could not read a result from the " + upstreamEngine
                + " engine for student " + studentId + ": " + describe(cause), cause);
        this.upstreamEngine = upstreamEngine;
        this.studentId = studentId;
    }

    private static String describe(Throwable cause) {
        if (cause == null) {
            return "unknown cause";
        }
        String message = cause.getMessage();
        return message == null ? cause.getClass().getSimpleName() : message;
    }

    public String getUpstreamEngine() {
        return upstreamEngine;
    }

    public Long getStudentId() {
        return studentId;
    }
}
