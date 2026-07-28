package com.smart.tutor.memory.dto;

public class MemoryArchivalResponse {

    private Long studentId;
    private int archivedCount;

    public MemoryArchivalResponse() {}

    public MemoryArchivalResponse(Long studentId, int archivedCount) {
        this.studentId = studentId;
        this.archivedCount = archivedCount;
    }

    public Long getStudentId() { return studentId; }
    public int getArchivedCount() { return archivedCount; }
}

