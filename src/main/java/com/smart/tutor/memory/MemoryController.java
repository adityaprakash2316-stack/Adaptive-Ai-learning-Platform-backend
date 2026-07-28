package com.smart.tutor.memory;

import com.smart.tutor.memory.dto.MemoryAnalyticsResponse;
import com.smart.tutor.memory.dto.MemoryArchivalResponse;
import com.smart.tutor.memory.dto.MemoryConsolidationResponse;
import com.smart.tutor.memory.dto.MemoryEntryRequest;
import com.smart.tutor.memory.dto.MemoryEntryResponse;
import com.smart.tutor.memory.dto.StudentMemorySummaryResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/memory")
@CrossOrigin(origins = "*")
public class MemoryController {

    private final StudentMemoryService memoryService;
    private final MemoryConsolidationService consolidationService;
    private final MemoryForgettingService forgettingService;
    private final MemoryAnalyticsService analyticsService;

    public MemoryController(StudentMemoryService memoryService,
                             MemoryConsolidationService consolidationService,
                             MemoryForgettingService forgettingService,
                             MemoryAnalyticsService analyticsService) {
        this.memoryService = memoryService;
        this.consolidationService = consolidationService;
        this.forgettingService = forgettingService;
        this.analyticsService = analyticsService;
    }

    @PostMapping
    public ResponseEntity<MemoryEntryResponse> record(@Valid @RequestBody MemoryEntryRequest request) {
        return ResponseEntity.ok(memoryService.record(request));
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<Page<MemoryEntryResponse>> history(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(memoryService.recentHistory(studentId, page, size));
    }

    @GetMapping("/{studentId}/resume")
    public ResponseEntity<StudentMemorySummaryResponse> resume(@PathVariable Long studentId) {
        return memoryService.resumeContext(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{studentId}/search")
    public ResponseEntity<Page<MemoryEntryResponse>> search(
            @PathVariable Long studentId,
            @RequestParam(required = false) Long conceptId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(memoryService.search(studentId, conceptId, keyword, page, size));
    }

    @GetMapping("/{studentId}/analytics")
    public ResponseEntity<MemoryAnalyticsResponse> analytics(@PathVariable Long studentId) {
        return ResponseEntity.ok(analyticsService.analyze(studentId));
    }

    @PostMapping("/{studentId}/consolidate")
    public ResponseEntity<MemoryConsolidationResponse> consolidate(@PathVariable Long studentId) {
        return ResponseEntity.ok(consolidationService.consolidate(studentId));
    }

    @PostMapping("/{studentId}/forget")
    public ResponseEntity<MemoryArchivalResponse> forget(@PathVariable Long studentId) {
        return ResponseEntity.ok(forgettingService.forget(studentId));
    }
}
