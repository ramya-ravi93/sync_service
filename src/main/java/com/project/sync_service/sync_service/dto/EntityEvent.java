package com.project.sync_service.sync_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY_ACTION;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityEvent {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventPayload {
        private String actor;

        private Map<String, Object> attributes;

        private Map<String, Object> changes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TransformedEventPayload {
        private Map<String, Object> attributes;

        @JsonProperty("connector_info")
        private ConnectorInfo connectorInfo;

        public ConnectorInfo getConnectorInfo() {
           return (this.connectorInfo == null) ? new ConnectorInfo() : this.connectorInfo;
        }
    }


    @Data
    @AllArgsConstructor
    public static class ConnectorInfo {
        public ConnectorInfo() {}

        @JsonProperty("connector_id")
        private String connectorId;

        @JsonProperty("source_service")
        private String sourceService;

        @JsonProperty("destination_service")
        private String destinationService;

        @JsonProperty("source_entity")
        private String sourceEntity;

        @JsonProperty("destination_entity")
        private String destinationEntity;
        
    }

    private String service;

    private ENTITY entity;

    @JsonProperty("payload_type")
    private String payloadType;

    private ENTITY_ACTION action;

    private String timestamp;

    @JsonProperty("event_dedup_id")
    private String eventDedupId;

    private EventPayload payload;

    private String id;

    @JsonProperty("transformed_payload")
    private TransformedEventPayload transformedPayload;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @JsonProperty("version")
    private int version;

}
