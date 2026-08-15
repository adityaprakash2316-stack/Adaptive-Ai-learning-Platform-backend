package com.smart.tutor.bookmark;

import com.smart.tutor.repository.BookmarkRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkRepository repository;

    public BookmarkService(BookmarkRepository repository) {
        this.repository = repository;
    }

    public List<BookmarkResponse> forStudent(Long studentId) {
        return repository.findByStudentIdOrderBySavedAtDesc(studentId).stream()
                .map(BookmarkResponse::new)
                .toList();
    }

    public void remove(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bookmark not found: " + id);
        }
        repository.deleteById(id);
    }
}