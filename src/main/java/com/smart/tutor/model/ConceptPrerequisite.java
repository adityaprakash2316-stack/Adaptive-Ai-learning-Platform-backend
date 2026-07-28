package com.smart.tutor.model;

import jakarta.persistence.*;

@Entity
@Table(name = "concept_prerequisites")
public class ConceptPrerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the concept that requires the prerequisite
    @Column(name = "concept_id", nullable = false)
    private Long conceptId;

    // the prerequisite concept that must be mastered first
    @Column(name = "prerequisite_id", nullable = false)
    private Long prerequisiteId;

    public ConceptPrerequisite() {}

    public ConceptPrerequisite(Long conceptId, Long prerequisiteId) {
        this.conceptId = conceptId;
        this.prerequisiteId = prerequisiteId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Long getPrerequisiteId() { return prerequisiteId; }
    public void setPrerequisiteId(Long prerequisiteId) { this.prerequisiteId = prerequisiteId; }
}
