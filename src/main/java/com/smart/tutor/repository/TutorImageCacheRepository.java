package com.smart.tutor.repository;

import com.smart.tutor.model.TutorImageCache;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorImageCacheRepository extends JpaRepository<TutorImageCache, String> {
}