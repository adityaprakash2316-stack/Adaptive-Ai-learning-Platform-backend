package com.smart.tutor.dto;

import com.smart.tutor.model.Chapter;

/**
 * Separate from ChapterDTO (which UploadedLearningMaterialDTO nests and
 * omits subjectId/unitNumber) since the Semester Learning browsing flow
 * needs both of those fields to match the frontend's ChapterSummary type.
 */
public class ChapterSummaryDTO {
    private Long id;
    private Long subjectId;
    private String name;
    private Integer unitNumber;
    private String description;

    public ChapterSummaryDTO() {}

    public static ChapterSummaryDTO from(Chapter chapter) {
        ChapterSummaryDTO dto = new ChapterSummaryDTO();
        dto.id = chapter.getId();
        dto.subjectId = chapter.getSubjectId();
        dto.name = chapter.getName();
        dto.unitNumber = chapter.getUnitNumber();
        dto.description = chapter.getDescription();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getUnitNumber() { return unitNumber; }
    public void setUnitNumber(Integer unitNumber) { this.unitNumber = unitNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}