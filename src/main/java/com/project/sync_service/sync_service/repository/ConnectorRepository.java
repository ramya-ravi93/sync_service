package com.project.sync_service.sync_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

import com.project.sync_service.sync_service.entity.Connector;


public interface ConnectorRepository extends JpaRepository <Connector, Long> {
    
    @NativeQuery("""
        SELECT c.* FROM connectors c
        WHERE c.source_service = :sourceService
          AND c.source_entity = :sourceEntity
          AND c.enabled = true
    """)
   public List<Connector> findBySourceServiceAndSourceEntity(
        @Param("sourceService") String sourceService,
        @Param("sourceEntity") String sourceEntity
    );

}
