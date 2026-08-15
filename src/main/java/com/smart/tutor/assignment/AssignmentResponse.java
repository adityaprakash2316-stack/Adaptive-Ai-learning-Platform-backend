package com.smart.tutor.assignment;

import com.smart.tutor.model.Assignment;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Wire shape for the Assignments page. The frontend's AssignmentItem
 * expects a pre-formatted {@code dueDateLabel} and an {@code urgent} flag
 * rather than a raw timestamp, so those are computed here instead of
 * pushing date-math into the client.
 */
public class AssignmentResponse {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d");

    private final Long id;
    private final String title;
    private final String subject;
    private final String dueDateLabel;
    private final String status;
    private final String grade;
    private final boolean urgent;

    public AssignmentResponse(Assignment assignment) {
        this.id = assignment.getId();
        this.title = assignment.getTitle();
        this.subject = assignment.getSubject();
        this.status = assignment.getStatus();
        this.grade = assignment.getGrade();
        this.dueDateLabel = formatDueDate(assignment.getDueDate());
        this.urgent = "pending".equals(assignment.getStatus())
                && !assignment.getDueDate().isBefore(LocalDateTime.now())
                && Duration.between(LocalDateTime.now(), assignment.getDueDate()).toHours() <= 48;
    }

    private static String formatDueDate(LocalDateTime dueDate) {
        LocalDateTime now = LocalDateTime.now();
        long daysUntil = Duration.between(now.toLocalDate().atStartOfDay(), dueDate.toLocalDate().atStartOfDay()).toDays();
        if (daysUntil < 0) return "Overdue";
        if (daysUntil == 0) return "Due today";
        if (daysUntil == 1) return "Due tomorrow";
        if (daysUntil <= 7) return "Due in " + daysUntil + " days";
        return "Due " + dueDate.format(DATE_FORMAT);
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

    public String getDueDateLabel() {
        return dueDateLabel;
    }

    public String getStatus() {
        return status;
    }

    public String getGrade() {
        return grade;
    }

    public boolean isUrgent() {
        return urgent;
    }
}