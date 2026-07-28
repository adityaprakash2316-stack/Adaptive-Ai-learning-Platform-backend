package com.smart.tutor.controller;

import com.smart.tutor.dto.RagIngestRequest;
import com.smart.tutor.model.DocumentChunk;
import com.smart.tutor.service.rag.RagIngestionService;
import com.smart.tutor.service.rag.RetrieverService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rag")
@CrossOrigin(origins = "*")
public class RagController {

    private final RagIngestionService ragIngestionService;
    private final RetrieverService retrieverService;

    public RagController(RagIngestionService ragIngestionService, RetrieverService retrieverService) {
        this.ragIngestionService = ragIngestionService;
        this.retrieverService = retrieverService;
    }

    @PostMapping("/ingest")
    public List<DocumentChunk> ingest(@Valid @RequestBody RagIngestRequest request) {
        return ragIngestionService.ingest(request.getSourceName(), request.getText(), request.getConceptId());
    }

    @GetMapping("/search")
    public List<String> search(@RequestParam String query,
                                @RequestParam(defaultValue = "3") int topK,
                                @RequestParam(required = false) Long conceptId) {
        return retrieverService.retrieveContext(query, topK, conceptId);
    }
}
