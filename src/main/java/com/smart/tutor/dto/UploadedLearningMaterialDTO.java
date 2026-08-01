package com.smart.tutor.dto;

import com.smart.tutor.model.UploadedLearningMaterial;

import java.time.LocalDateTime;
import java.util.List;

public class UploadedLearningMaterialDTO {
    private Long id;
    private Long subjectId;
    private String fileName;
    private String fileType;
    private String status;
    private String failureReason;
    private Integer chapterCount;
    private Integer topicCount;
    private LocalDateTime uploadedAt;
    private LocalDateTime analyzedAt;
    private List<ChapterDTO> chapters; // populated only when requested with detail=true

    public UploadedLearningMaterialDTO() {}

    public static UploadedLearningMaterialDTO from(UploadedLearningMaterial material) {
        UploadedLearningMaterialDTO dto = new UploadedLearningMaterialDTO();
        dto.id = material.getId();
        dto.subjectId = material.getSubjectId();
        dto.fileName = material.getFileName();
        dto.fileType = material.getFileType().name();
        dto.status = material.getStatus().name();
        dto.failureReason = material.getFailureReason();
        dto.chapterCount = material.getChapterCount();
        dto.topicCount = material.getTopicCount();
        dto.uploadedAt = material.getUploadedAt();
        dto.analyzedAt = material.getAnalyzedAt();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public Integer getChapterCount() { return chapterCount; }
    public void setChapterCount(Integer chapterCount) { this.chapterCount = chapterCount; }

    public Integer getTopicCount() { return topicCount; }
    public void setTopicCount(Integer topicCount) { this.topicCount = topicCount; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }

    public List<ChapterDTO> getChapters() { return chapters; }
    public void setChapters(List<ChapterDTO> chapters) { this.chapters = chapters; }
}