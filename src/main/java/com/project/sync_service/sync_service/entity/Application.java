package com.project.sync_service.sync_service.entity;

import java.sql.Timestamp;

import jakarta.persistence.*;

@Entity
@Table(name = "application")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sourceService;
    private String destinationService;
    private Boolean enabled;

    private Timestamp createdBy;
    private Timestamp updatedBy;
}