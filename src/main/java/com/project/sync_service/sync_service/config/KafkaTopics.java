package com.project.sync_service.sync_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KafkaTopics {
    @Value("${app.kafka.topic.entity-sync}")
    public String ENTITY_SYNC_TOPIC;

    @Value("${services.service-map[crm-service].reverse-sync-topic}")
    public static String CRM_SERVICE_REVERSE_SYNC_TOPIC;


}

