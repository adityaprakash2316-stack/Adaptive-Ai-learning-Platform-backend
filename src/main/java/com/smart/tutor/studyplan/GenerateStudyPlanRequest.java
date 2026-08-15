package com.smart.tutor.studyplan;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * "Generate my study plan" input: which syllabus subjects to pull topics
 * from, and which days of the week the student is free to study. Chapters
 * -> topics come from the real syllabus (SemesterLearningService), not
 * freeform text.
 */
public class GenerateStudyPlanRequest {

    @NotNull
    private Long studentId;

    @NotEmpty
    private List<Long> subjectIds;

    /** Lowercase 3-letter day codes: mon, tue, wed, thu, fri, sat, sun. */
    @NotEmpty
    private List<String> days;

    /** 24-hour clock hour to start each day's first session at, e.g. 17 for 5pm. Defaults to 17. */
    private Integer startHour = 17;

    /** Minutes per study session. Defaults to 45. */
    private Integer sessionMinutes = 45;

    public GenerateStudyPlanRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public List<Long> getSubjectIds() {
        return subjectIds;
    }

    public void setSubjectIds(List<Long> subjectIds) {
        this.subjectIds = subjectIds;
    }

    public List<String> getDays() {
        return days;
    }

    public void setDays(List<String> days) {
        this.days = days;
    }

    public Integer getStartHour() {
        return startHour;
    }

    public void setStartHour(Integer startHour) {
        this.startHour = startHour;
    }

    public Integer getSessionMinutes() {
        return sessionMinutes;
    }

    public void setSessionMinutes(Integer sessionMinutes) {
        this.sessionMinutes = sessionMinutes;
    }
}