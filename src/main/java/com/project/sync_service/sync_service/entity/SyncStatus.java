package com.project.sync_service.sync_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.OffsetDateTime;

@Entity
@Data
@Table(name = "sync_status")
public class SyncStatus {

    @Id
    @Column(name = "connection_id", nullable = false)
    private String connectionId;

    @Column(name = "source_service")
    private String sourceService;

    @Column(name = "destination_service")
    private String destinationService;

    @Column(name = "source_entity")
    private String sourceEntity;

    @Column(name = "destination_entity")
    private String destinationEntity;

    @Column(name = "source_id")
    private String sourceId;

    @Column(name = "destination_id")
    private String destinationId;

    @Column(name = "source_updated_at")
    private OffsetDateTime sourceUpdatedAt;

    @Column(name = "destination_updated_at")
    private OffsetDateTime destinationUpdatedAt;

    @Column(name = "latest_sync_at")
    private OffsetDateTime latestSyncAt;

    @Column(name = "latest_sync_status")
    private String latestSyncStatus;

    @Column(name = "latest_sync_type")
    private String latestSyncType;

    @Column(name = "created_at", insertable = false, updatable = false, columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false, columnDefinition = "TIMESTAMPTZ DEFAULT now()")
    private OffsetDateTime updatedAt;

    public SyncStatus() {}

}