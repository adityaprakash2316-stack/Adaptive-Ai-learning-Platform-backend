package com.smart.tutor.controller;

import com.smart.tutor.dto.AddSubjectRelationRequest;
import com.smart.tutor.dto.StudentAcademicProfileDTO;
import com.smart.tutor.dto.SubjectSummaryDTO;
import com.smart.tutor.dto.UpdateAcademicProfilePayload;
import com.smart.tutor.service.StudentAcademicProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Learning Planner: Semester Profile panel. GET /subjects is mapped before
 * (and takes precedence over, per Spring's literal-over-variable matching)
 * GET /{studentId} for the same reason DocumentUploadController keeps
 * "/upload/{materialId}" distinct from any bare-collection route.
 */
@RestController
@RequestMapping("/api/learning-planner/profile")
@CrossOrigin(origins = "*")
public class StudentAcademicProfileController {

    private final StudentAcademicProfileService profileService;

    public StudentAcademicProfileController(StudentAcademicProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/subjects")
    public List<SubjectSummaryDTO> subjectCatalog(@RequestParam(required = false) Integer semester) {
        return profileService.subjectCatalog(semester);
    }

    @GetMapping("/{studentId}")
    public StudentAcademicProfileDTO getProfile(@PathVariable Long studentId) {
        return profileService.getProfile(studentId);
    }

    @PutMapping("/{studentId}")
    public StudentAcademicProfileDTO updateProfile(@PathVariable Long studentId,
                                                    @RequestBody UpdateAcademicProfilePayload payload) {
        return profileService.updateProfile(studentId, payload);
    }

    @PostMapping("/{studentId}/subjects")
    public StudentAcademicProfileDTO addSubject(@PathVariable Long studentId,
                                                 @Valid @RequestBody AddSubjectRelationRequest request) {
        return profileService.addSubjectRelation(studentId, request);
    }
}