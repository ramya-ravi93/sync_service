package com.project.sync_service.sync_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.sync_service.sync_service.entity.SyncStatus;

public interface SyncStatusRepository extends JpaRepository<SyncStatus, Long> {
    
    public SyncStatus findByConnectionIdAndSourceId(String connectionId, String soureceId);
}
