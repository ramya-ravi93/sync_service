package com.project.sync_service.sync_service.service.producers;

import java.time.Instant;
import java.util.HashMap;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.sync_service.sync_service.dto.EntityDto;
import com.project.sync_service.sync_service.dto.EntityEvent;
import com.project.sync_service.sync_service.dto.TimestampDto;
import com.project.sync_service.sync_service.util.GlobalConstants;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY_ACTION;

@Service
public class EntityProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    ObjectMapper objectMapper;

    public EntityProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserEntityCreatedMessage(ENTITY entity, ENTITY_ACTION action, EntityDto dto) {
        try {

            EntityEvent.EventPayload payload = EntityEvent.EventPayload.builder()
                                                .attributes(convertDtoToHashMap(dto))
                                                .build();
            
            EntityEvent event = EntityEvent.builder()
            .entity(entity)
            .action(action)
            .id(String.valueOf(dto.getId()))
            .payloadType(entity+"_"+action)
            .timestamp(Instant.now().toString())
            .eventDedupId(UUID.randomUUID().toString())
            .service(GlobalConstants.SERVICE_NAME)
            .createdAt(dto.getCreatedAt())
            .updatedAt(dto.getUpdatedAt())
            .payload(payload).build();
            
            String message = objectMapper.writeValueAsString(event);
            sendToEntitesSyncTopic(message);
        
        } catch (Exception e) {
            System.err.println("Failed to serialize Kafka message: " + e.getMessage());
        }
       
    }

    private HashMap<String, Object> convertDtoToHashMap(EntityDto dto) {
        var map = new HashMap<String, Object>();
        try {
           map = objectMapper.convertValue(dto,HashMap.class);   
        } catch(Exception ex) {
            
        }
        return map;
    }

    private void sendToEntitesSyncTopic(String message) {
        kafkaTemplate.send("entities-sync", message);   
    }

}

