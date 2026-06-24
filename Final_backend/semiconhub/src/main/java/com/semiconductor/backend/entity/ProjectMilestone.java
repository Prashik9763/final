package com.semiconductor.backend.entity;


import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "project_milestones")
public class ProjectMilestone extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "milestone_id")
    private UUID milestoneId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(name = "milestone_name")
    private String milestoneName;

    @Column(name = "milestone_description")
    private String milestoneDescription;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "milestone_status")
    private String milestoneStatus;
}

