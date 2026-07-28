package com.smart.tutor.memory.dto;

public class MemoryConsolidationResponse {

    private Long studentId;
    private int groupsConsolidated;
    private int entriesSuperseded;

    public MemoryConsolidationResponse() {}

    public MemoryConsolidationResponse(Long studentId, int groupsConsolidated, int entriesSuperseded) {
        this.studentId = studentId;
        this.groupsConsolidated = groupsConsolidated;
        this.entriesSuperseded = entriesSuperseded;
    }

    public Long getStudentId() { return studentId; }
    public int getGroupsConsolidated() { return groupsConsolidated; }
    public int getEntriesSuperseded() { return entriesSuperseded; }
}

