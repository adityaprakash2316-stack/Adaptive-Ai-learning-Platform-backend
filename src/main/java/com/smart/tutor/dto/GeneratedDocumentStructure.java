package com.smart.tutor.dto;

import java.util.List;

public class GeneratedDocumentStructure {
    private String subjectName;
    private List<GeneratedChapterDraft> chapters;

    public GeneratedDocumentStructure() {}

    public GeneratedDocumentStructure(String subjectName, List<GeneratedChapterDraft> chapters) {
        this.subjectName = subjectName;
        this.chapters = chapters;
    }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public List<GeneratedChapterDraft> getChapters() { return chapters; }
    public void setChapters(List<GeneratedChapterDraft> chapters) { this.chapters = chapters; }
}