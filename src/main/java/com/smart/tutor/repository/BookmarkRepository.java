package com.smart.tutor.repository;

import com.smart.tutor.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    List<Bookmark> findByStudentIdOrderBySavedAtDesc(Long studentId);
}