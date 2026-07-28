package com.smart.tutor.service;

import com.smart.tutor.model.PromptVersion;
import com.smart.tutor.repository.PromptVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lets prompts be versioned and swapped without a code deploy: store
 * PromptVersion rows, mark one active per name, and callers fetch by name.
 * If nothing is configured in the DB yet, callers fall back to their
 * hardcoded default so the system still works out of the box.
 */
@Service
public class PromptTemplateService {

    private final PromptVersionRepository repository;

    public PromptTemplateService(PromptVersionRepository repository) {
        this.repository = repository;
    }

    public String getActiveOrDefault(String name, String defaultContent) {
        return repository.findByNameAndActiveTrue(name)
                .map(PromptVersion::getContent)
                .orElse(defaultContent);
    }

    @Transactional
    public PromptVersion createNewVersion(String name, String content) {
        List<PromptVersion> existing = repository.findByNameOrderByVersionDesc(name);
        int nextVersion = existing.isEmpty() ? 1 : existing.get(0).getVersion() + 1;

        PromptVersion version = new PromptVersion();
        version.setName(name);
        version.setVersion(nextVersion);
        version.setContent(content);
        version.setActive(false);
        version.setCreatedAt(LocalDateTime.now());
        return repository.save(version);
    }

    @Transactional
    public void activate(Long promptVersionId) {
        PromptVersion toActivate = repository.findById(promptVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown prompt version: " + promptVersionId));

        repository.findByNameOrderByVersionDesc(toActivate.getName())
                .forEach(v -> v.setActive(v.getId().equals(promptVersionId)));
        // findByNameOrderByVersionDesc returns managed entities within this
        // transaction, so the active-flag flips are persisted on flush.
    }
}
