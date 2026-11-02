package com.workWizard.backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "defects")
@Getter
@Setter
public class Defect {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "defect_number", unique = true, nullable = false)
    private String defectNumber;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DefectStatus status = DefectStatus.NEW;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "date_created", nullable = false)
    private Instant dateCreated = Instant.now();

    @Column(name = "originator_id", nullable = false)
    private Long originatorId;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(name = "component_id", nullable = false)
    private Long componentId;
}
