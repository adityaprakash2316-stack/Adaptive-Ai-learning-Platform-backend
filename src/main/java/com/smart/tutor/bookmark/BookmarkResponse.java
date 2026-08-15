package com.smart.tutor.bookmark;

import com.smart.tutor.model.Bookmark;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Wire shape for the Bookmarks page. The frontend's BookmarkItem expects a
 * pre-formatted {@code savedAtLabel} rather than a raw timestamp, so it's
 * computed here instead of pushing date-math into the client.
 */
public class BookmarkResponse {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d");

    private final Long id;
    private final String title;
    private final String type;
    private final String href;
    private final String savedAtLabel;

    public BookmarkResponse(Bookmark bookmark) {
        this.id = bookmark.getId();
        this.title = bookmark.getTitle();
        this.type = bookmark.getType();
        this.href = bookmark.getHref();
        this.savedAtLabel = formatSavedAt(bookmark.getSavedAt());
    }

    private static String formatSavedAt(LocalDateTime savedAt) {
        long hours = Duration.between(savedAt, LocalDateTime.now()).toHours();
        if (hours < 1) return "just now";
        if (hours < 24) return hours + (hours == 1 ? " hour ago" : " hours ago");
        long days = hours / 24;
        if (days < 7) return days + (days == 1 ? " day ago" : " days ago");
        return savedAt.format(DATE_FORMAT);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public String getHref() {
        return href;
    }

    public String getSavedAtLabel() {
        return savedAtLabel;
    }
}