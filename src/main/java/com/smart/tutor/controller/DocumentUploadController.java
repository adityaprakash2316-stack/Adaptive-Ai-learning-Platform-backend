package com.smart.tutor.controller;

import com.smart.tutor.dto.UploadedLearningMaterialDTO;
import com.smart.tutor.service.DocumentUploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Learning Planner Mode 3: "Upload College Material". Once a file is
 * analyzed (see DocumentUploadService), its resulting chapters/topics are
 * ordinary rows in the existing subjects/chapters/topics tables -- browsing
 * and launching them goes through SemesterLearningController's endpoints
 * exactly like Mode 2, using the subjectId this returns.
 */
@RestController
@RequestMapping("/api/learning-planner/upload")
@CrossOrigin(origins = "*")
public class DocumentUploadController {

    private final DocumentUploadService documentUploadService;

    public DocumentUploadController(DocumentUploadService documentUploadService) {
        this.documentUploadService = documentUploadService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public UploadedLearningMaterialDTO upload(@RequestParam Long studentId, @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        return documentUploadService.uploadAndAnalyze(studentId, file);
    }

    @GetMapping
    public List<UploadedLearningMaterialDTO> listForStudent(@RequestParam Long studentId) {
        return documentUploadService.listForStudent(studentId);
    }

    @GetMapping("/{materialId}")
    public UploadedLearningMaterialDTO get(@PathVariable Long materialId) {
        return documentUploadService.getWithChapters(materialId);
    }
}