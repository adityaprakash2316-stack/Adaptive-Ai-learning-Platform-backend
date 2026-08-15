package com.smart.tutor.studyplan;

import com.smart.tutor.model.StudyPlanItem;

/**
 * Wire shape mirroring the frontend's StudyPlanItem exactly (id, title,
 * subject, day, startTimeLabel, endTimeLabel, completed).
 */
public class StudyPlanItemResponse {

    private final Long id;
    private final String title;
    private final String subject;
    private final String day;
    private final String startTimeLabel;
    private final String endTimeLabel;
    private final boolean completed;
    /** Null for freeform items with no syllabus backing. When present, the frontend can launch
     * the matching tutoring session via POST /api/learning-planner/semester/topics/{topicId}/launch. */
    private final Long topicId;

    public StudyPlanItemResponse(StudyPlanItem item) {
        this.id = item.getId();
        this.title = item.getTitle();
        this.subject = item.getSubject();
        this.day = item.getDay();
        this.startTimeLabel = item.getStartTime();
        this.endTimeLabel = item.getEndTime();
        this.completed = item.isCompleted();
        this.topicId = item.getTopicId();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public String getDay() {
        return day;
    }

    public String getStartTimeLabel() {
        return startTimeLabel;
    }

    public String getEndTimeLabel() {
        return endTimeLabel;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Long getTopicId() {
        return topicId;
    }
}