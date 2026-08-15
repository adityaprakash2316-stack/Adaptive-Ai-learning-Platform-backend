package com.smart.tutor.assignment;

import com.smart.tutor.model.Assignment;
import com.smart.tutor.repository.AssignmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository repository;

    public AssignmentService(AssignmentRepository repository) {
        this.repository = repository;
    }

    public List<AssignmentResponse> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByDueDateAsc(studentId).stream()
                .map(AssignmentResponse::new)
                .toList();
    }

    public AssignmentResponse submit(Long id) {
        Assignment assignment = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found: " + id));
        assignment.setStatus("submitted");
        return new AssignmentResponse(repository.save(assignment));
    }
}