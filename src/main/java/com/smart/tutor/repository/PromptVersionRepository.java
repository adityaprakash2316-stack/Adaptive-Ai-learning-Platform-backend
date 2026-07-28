package com.smart.tutor.repository;

import com.smart.tutor.model.PromptVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PromptVersionRepository extends JpaRepository<PromptVersion, Long> {
    Optional<PromptVersion> findByNameAndActiveTrue(String name);
    List<PromptVersion> findByNameOrderByVersionDesc(String name);
}
