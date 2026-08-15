package com.smart.tutor.controller;

import com.smart.tutor.bookmark.BookmarkResponse;
import com.smart.tutor.bookmark.BookmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Backs the student-facing Bookmarks page. Previously had no backend
 * resource at all - the frontend was pointed at a literal
 * /UNMAPPED/bookmarks placeholder path.
 */
@RestController
@RequestMapping("/api/v1/bookmarks")
public class BookmarkController {

    private final BookmarkService service;

    public BookmarkController(BookmarkService service) {
        this.service = service;
    }

    @GetMapping("/student/{studentId}")
    public List<BookmarkResponse> forStudent(@PathVariable Long studentId) {
        return service.forStudent(studentId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }
}