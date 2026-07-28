package com.smart.tutor.controller;

import com.smart.tutor.dto.PromptVersionRequest;
import com.smart.tutor.model.PromptVersion;
import com.smart.tutor.repository.PromptVersionRepository;
import com.smart.tutor.service.PromptTemplateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prompts")
@CrossOrigin(origins = "*")
public class PromptVersionController {

    private final PromptTemplateService promptTemplateService;
    private final PromptVersionRepository promptVersionRepository;

    public PromptVersionController(PromptTemplateService promptTemplateService,
                                    PromptVersionRepository promptVersionRepository) {
        this.promptTemplateService = promptTemplateService;
        this.promptVersionRepository = promptVersionRepository;
    }

    @PostMapping
    public PromptVersion create(@Valid @RequestBody PromptVersionRequest request) {
        return promptTemplateService.createNewVersion(request.getName(), request.getContent());
    }

    @PostMapping("/{id}/activate")
    public void activate(@PathVariable Long id) {
        promptTemplateService.activate(id);
    }

    @GetMapping("/{name}")
    public List<PromptVersion> list(@PathVariable String name) {
        return promptVersionRepository.findByNameOrderByVersionDesc(name);
    }
}
