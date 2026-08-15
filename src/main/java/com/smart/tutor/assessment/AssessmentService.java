package com.smart.tutor.assessment;

import com.smart.tutor.model.Assessment;
import com.smart.tutor.repository.AssessmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AssessmentService {

    private final AssessmentRepository repository;

    public AssessmentService(AssessmentRepository repository) {
        this.repository = repository;
    }

    public List<Assessment> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    /** Starts (or resumes) an assessment: "not-started" -> "in-progress", "in-progress" stays as-is. */
    public Assessment start(Long id) {
        Assessment assessment = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assessment not found: " + id));
        if ("not-started".equals(assessment.getStatus())) {
            assessment.setStatus("in-progress");
            assessment = repository.save(assessment);
        }
        return assessment;
    }
}