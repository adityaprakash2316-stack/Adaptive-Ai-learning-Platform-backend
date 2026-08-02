package com.smart.tutor.service;

import com.smart.tutor.dto.AddSubjectRelationRequest;
import com.smart.tutor.dto.StudentAcademicProfileDTO;
import com.smart.tutor.dto.SubjectSummaryDTO;
import com.smart.tutor.dto.UpdateAcademicProfilePayload;
import com.smart.tutor.model.StudentAcademicProfile;
import com.smart.tutor.model.StudentSubjectRelation;
import com.smart.tutor.model.Subject;
import com.smart.tutor.repository.StudentAcademicProfileRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.repository.StudentSubjectRelationRepository;
import com.smart.tutor.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Learning Planner: Semester Profile panel. Backs the "current / selected /
 * favorite subjects" list and basic academic info (semester, branch,
 * course, year) shown before a student picks a learning mode.
 */
@Service
public class StudentAcademicProfileService {

    private final StudentAcademicProfileRepository profileRepository;
    private final StudentSubjectRelationRepository relationRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;

    public StudentAcademicProfileService(StudentAcademicProfileRepository profileRepository,
                                          StudentSubjectRelationRepository relationRepository,
                                          SubjectRepository subjectRepository,
                                          StudentRepository studentRepository) {
        this.profileRepository = profileRepository;
        this.relationRepository = relationRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
    }

    public StudentAcademicProfileDTO getProfile(Long studentId) {
        StudentAcademicProfile profile = profileRepository.findById(studentId).orElseGet(() -> emptyProfile(studentId));
        return toDto(profile);
    }

    @Transactional
    public StudentAcademicProfileDTO updateProfile(Long studentId, UpdateAcademicProfilePayload payload) {
        requireStudent(studentId);
        StudentAcademicProfile profile = profileRepository.findById(studentId).orElseGet(() -> emptyProfile(studentId));
        if (payload.getCurrentSemester() != null) profile.setCurrentSemester(payload.getCurrentSemester());
        if (payload.getBranch() != null) profile.setBranch(payload.getBranch());
        if (payload.getCourse() != null) profile.setCourse(payload.getCourse());
        if (payload.getAcademicYear() != null) profile.setAcademicYear(payload.getAcademicYear());
        profileRepository.save(profile);
        return toDto(profile);
    }

    @Transactional
    public StudentAcademicProfileDTO addSubjectRelation(Long studentId, AddSubjectRelationRequest request) {
        requireStudent(studentId);
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown subject: " + request.getSubjectId()));
        StudentSubjectRelation.RelationType relationType = parseRelationType(request.getRelationType());

        relationRepository.findByStudentIdAndSubjectIdAndRelationType(studentId, subject.getId(), relationType)
                .orElseGet(() -> {
                    StudentSubjectRelation relation = new StudentSubjectRelation();
                    relation.setStudentId(studentId);
                    relation.setSubjectId(subject.getId());
                    relation.setRelationType(relationType);
                    return relationRepository.save(relation);
                });

        StudentAcademicProfile profile = profileRepository.findById(studentId).orElseGet(() -> emptyProfile(studentId));
        return toDto(profile);
    }

    public List<SubjectSummaryDTO> subjectCatalog(Integer semesterNumber) {
        List<Subject> subjects = semesterNumber != null
                ? subjectRepository.findBySemesterNumber(semesterNumber)
                : subjectRepository.findAll();
        return subjects.stream().map(SubjectSummaryDTO::from).toList();
    }

    private void requireStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Unknown student: " + studentId);
        }
    }

    private StudentAcademicProfile emptyProfile(Long studentId) {
        StudentAcademicProfile profile = new StudentAcademicProfile();
        profile.setStudentId(studentId);
        return profile;
    }

    private StudentAcademicProfileDTO toDto(StudentAcademicProfile profile) {
        Long studentId = profile.getStudentId();
        List<StudentSubjectRelation> relations = relationRepository.findByStudentId(studentId);

        List<Long> subjectIds = relations.stream().map(StudentSubjectRelation::getSubjectId).distinct().toList();
        Map<Long, Subject> subjectsById = subjectRepository.findAllById(subjectIds).stream()
                .collect(Collectors.toMap(Subject::getId, s -> s));

        StudentAcademicProfileDTO dto = new StudentAcademicProfileDTO();
        dto.setStudentId(studentId);
        dto.setCurrentSemester(profile.getCurrentSemester());
        dto.setBranch(profile.getBranch());
        dto.setCourse(profile.getCourse());
        dto.setAcademicYear(profile.getAcademicYear());
        dto.setCurrentSubjects(filterByType(relations, subjectsById, StudentSubjectRelation.RelationType.CURRENT));
        dto.setSelectedSubjects(filterByType(relations, subjectsById, StudentSubjectRelation.RelationType.SELECTED));
        dto.setFavoriteSubjects(filterByType(relations, subjectsById, StudentSubjectRelation.RelationType.FAVORITE));
        return dto;
    }

    private List<SubjectSummaryDTO> filterByType(List<StudentSubjectRelation> relations, Map<Long, Subject> subjectsById,
                                                  StudentSubjectRelation.RelationType type) {
        return relations.stream()
                .filter(r -> r.getRelationType() == type)
                .map(r -> subjectsById.get(r.getSubjectId()))
                .filter(Objects::nonNull)
                .map(SubjectSummaryDTO::from)
                .toList();
    }

    private StudentSubjectRelation.RelationType parseRelationType(String value) {
        try {
            return StudentSubjectRelation.RelationType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid relation type: " + value + ". Expected CURRENT, SELECTED, or FAVORITE.");
        }
    }
}