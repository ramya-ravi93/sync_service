package com.project.sync_service.sync_service.connectors;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.sync_service.sync_service.dto.EntityEvent;
import com.project.sync_service.sync_service.dto.EntityEvent.ConnectorInfo;
import com.project.sync_service.sync_service.entity.SyncStatus;
import com.project.sync_service.sync_service.service.SyncStatusService;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY_ACTION;

@Service
public class CrmReverseSyncConsumer {
    
    @Autowired
    RestTemplate restTemplate;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    CrmExternalMockService crmExternalMockService;

    @Autowired
    SyncStatusService syncStatusService;

    @KafkaListener(topics = "${services.service-map[crm-service].reverse-sync-topic}", groupId = "reverse-sync-group", autoStartup = "${listen.auto.start:true}")
    public void listen(ConsumerRecord<String, String> record) {
    try {
        if(record != null) {
            EntityEvent event = mapper.readValue(record.value(), EntityEvent.class);
            ConnectorInfo connectorInfo = event.getTransformedPayload().getConnectorInfo();
             SyncStatus syncStatus = syncStatusService.getByConnectionIdAndSourceId(connectorInfo.getConnectorId(), event.getId());
            if (shouldSync(event, syncStatus)) {
                handleReverseSync(event, syncStatus);
            }
        }
    } catch (Exception e) {
         System.out.println(e.getMessage());
    }
   }

    @Retryable(value = { RateLimitException.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void handleReverseSync(EntityEvent event, SyncStatus syncStatus) throws Exception {
            try {
                sendToExternalAPI(event.getTransformedPayload().getAttributes(), event.getAction());
                updateSyncStatus(event, syncStatus, "success");
            } catch (Exception e){
                updateSyncStatus(event, syncStatus, "failed");
            }
    }

    private boolean shouldSync(EntityEvent event, SyncStatus syncStatus) {
        return syncStatus == null || syncStatus.getDestinationUpdatedAt().isBefore(event.getUpdatedAt());
    }

    private void sendToExternalAPI(Map<String, Object> data, ENTITY_ACTION action) {
        try {
                ResponseEntity<String> response = null;
                switch(action){
                    case ENTITY_ACTION.CREATE:
                        //destination_id = crmExternalMockService.getByLookup("name", "value"). //Use the lookup api to fetch the destination id
                        response = crmExternalMockService.insert(data);
                        break;
                    case ENTITY_ACTION.UPDATE:
                        //response = crmExternalMockService.update(id, data);
                        //break;
                    break;
                }
                
                if (response != null && response.getStatusCode().value() == 429) {
                    throw new RateLimitException("Rate limited");
                } else if ( response != null && !response.getStatusCode().is2xxSuccessful()) {
                    throw new RuntimeException("Failed to sync");
                }
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException("Rate limited");
        }
    }

    @Recover
    public void recover(RateLimitException ex, EntityEvent message) {
        System.err.println("Failed after retries. Sending to DLQ: " + message);
        kafkaTemplate.send("crm-reverse-sync-dlq", message.toString());
    }

    private SyncStatus updateSyncStatus(EntityEvent event, SyncStatus syncStatus, String status) throws JsonProcessingException {
        if(syncStatus == null) {
            syncStatus = new SyncStatus();
            syncStatus.setConnectionId(event.getTransformedPayload().getConnectorInfo().getConnectorId());
            syncStatus.setSourceService(event.getTransformedPayload().getConnectorInfo().getSourceService());
            syncStatus.setDestinationService(event.getTransformedPayload().getConnectorInfo().getDestinationService());
            syncStatus.setSourceEntity(event.getTransformedPayload().getConnectorInfo().getSourceEntity());
            syncStatus.setDestinationEntity(event.getTransformedPayload().getConnectorInfo().getDestinationEntity());
            syncStatus.setSourceId(event.getId());
        }
        syncStatus.setLatestSyncStatus(status);
        syncStatus.setLatestSyncAt(OffsetDateTime.now(ZoneOffset.UTC));
        if(status =="success"){
            syncStatus.setSourceUpdatedAt(event.getUpdatedAt());
            syncStatus.setDestinationUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        } else {
            syncStatus.setSourceUpdatedAt(event.getUpdatedAt());
        }

        System.out.println(mapper.writeValueAsString(syncStatus));
        return syncStatusService.save(syncStatus);
    }

}
