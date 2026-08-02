package com.smart.tutor.repository;

import com.smart.tutor.model.RoadmapNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoadmapNodeRepository extends JpaRepository<RoadmapNode, Long> {
    List<RoadmapNode> findByRoadmapIdOrderByPositionAsc(Long roadmapId);
}