package com.smart.tutor.service;

import com.smart.tutor.dto.CreateRoadmapRequest;
import com.smart.tutor.dto.CustomRoadmapDTO;
import com.smart.tutor.dto.RoadmapNodeSummaryDTO;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.CustomRoadmap;
import com.smart.tutor.model.RoadmapNode;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.CustomRoadmapRepository;
import com.smart.tutor.repository.RoadmapNodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Learning Planner Mode 4: Custom Roadmap. A student-authored ordered list
 * of topic names; each node lazily gets a Concept (and becomes launchable
 * into tutoring) on first launch, the same lazy pattern
 * SemesterLearningService.launchTopic and LearnAnyTopicService use.
 */
@Service
public class LearningRoadmapService {

    private static final String DEFAULT_DIFFICULTY = "MEDIUM";
    private static final String ROADMAP_SUBJECT = "custom roadmap";

    private final CustomRoadmapRepository roadmapRepository;
    private final RoadmapNodeRepository nodeRepository;
    private final ConceptRepository conceptRepository;
    private final TutoringService tutoringService;

    public LearningRoadmapService(CustomRoadmapRepository roadmapRepository, RoadmapNodeRepository nodeRepository,
                                   ConceptRepository conceptRepository, TutoringService tutoringService) {
        this.roadmapRepository = roadmapRepository;
        this.nodeRepository = nodeRepository;
        this.conceptRepository = conceptRepository;
        this.tutoringService = tutoringService;
    }

    public List<CustomRoadmapDTO> roadmapsForStudent(Long studentId) {
        return roadmapRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toDto)
                .toList();
    }

    public CustomRoadmapDTO getRoadmap(Long roadmapId) {
        CustomRoadmap roadmap = requireRoadmap(roadmapId);
        return toDto(roadmap);
    }

    @Transactional
    public CustomRoadmapDTO createRoadmap(CreateRoadmapRequest request) {
        CustomRoadmap roadmap = new CustomRoadmap();
        roadmap.setStudentId(request.getStudentId());
        roadmap.setTitle(request.getTitle().trim());
        roadmap = roadmapRepository.save(roadmap);

        int position = 1;
        for (String topicName : request.getTopicNames()) {
            if (topicName == null || topicName.isBlank()) continue;
            RoadmapNode node = new RoadmapNode();
            node.setRoadmapId(roadmap.getId());
            node.setTopicName(topicName.trim());
            node.setPosition(position++);
            node.setStatus(RoadmapNode.Status.NOT_STARTED);
            nodeRepository.save(node);
        }

        return toDto(roadmap);
    }

    @Transactional
    public TutoringTurnResponse launchNode(Long nodeId) {
        RoadmapNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown roadmap node: " + nodeId));
        CustomRoadmap roadmap = requireRoadmap(node.getRoadmapId());

        Concept concept = conceptRepository.findByName(node.getTopicName()).orElseGet(() -> {
            Concept fresh = new Concept();
            fresh.setName(node.getTopicName());
            fresh.setDescription("Auto-created from custom roadmap \"" + roadmap.getTitle() + "\".");
            fresh.setDifficulty(DEFAULT_DIFFICULTY);
            fresh.setSubject(ROADMAP_SUBJECT);
            return conceptRepository.save(fresh);
        });

        if (node.getConceptId() == null) {
            node.setConceptId(concept.getId());
        }
        if (node.getStatus() == RoadmapNode.Status.NOT_STARTED) {
            node.setStatus(RoadmapNode.Status.IN_PROGRESS);
        }
        nodeRepository.save(node);

        return tutoringService.startSession(roadmap.getStudentId(), concept.getId());
    }

    @Transactional
    public CustomRoadmapDTO completeNode(Long nodeId) {
        RoadmapNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown roadmap node: " + nodeId));
        node.setStatus(RoadmapNode.Status.COMPLETED);
        nodeRepository.save(node);

        CustomRoadmap roadmap = requireRoadmap(node.getRoadmapId());
        return toDto(roadmap);
    }

    private CustomRoadmap requireRoadmap(Long roadmapId) {
        return roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown roadmap: " + roadmapId));
    }

    private CustomRoadmapDTO toDto(CustomRoadmap roadmap) {
        List<RoadmapNodeSummaryDTO> nodes = nodeRepository.findByRoadmapIdOrderByPositionAsc(roadmap.getId()).stream()
                .map(RoadmapNodeSummaryDTO::from)
                .toList();
        return CustomRoadmapDTO.from(roadmap, nodes);
    }
}