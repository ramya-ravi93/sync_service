package com.project.sync_service.sync_service.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "connectors")
@Getter
@Setter
public class Connector {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long applicationId;
    private String sourceEntity;
    private String destinationEntity;
    private String sourceService;
    private String destinationService;
    private Boolean enabled;

    @Column(columnDefinition = "jsonb")
    private String fieldMapper;

    private Timestamp createdBy;
    private Timestamp updatedBy;
}
