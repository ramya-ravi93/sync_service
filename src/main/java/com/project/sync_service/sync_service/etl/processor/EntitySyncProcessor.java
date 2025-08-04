package com.project.sync_service.sync_service.etl.processor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bazaarvoice.jolt.Chainr;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.sync_service.sync_service.config.ServiceProperties;
import com.project.sync_service.sync_service.config.ServiceProperties.ServiceInfo;
import com.project.sync_service.sync_service.dto.EntityEvent;
import com.project.sync_service.sync_service.dto.EntityEvent.ConnectorInfo;
import com.project.sync_service.sync_service.dto.EntityEvent.TransformedEventPayload;
import com.project.sync_service.sync_service.entity.Connector;
import com.project.sync_service.sync_service.service.ConnectorService;

@Component("entitySyncProcessor")
public class EntitySyncProcessor implements Processor {

    private static final Logger logger = LoggerFactory.getLogger(EntitySyncProcessor.class);

    @Autowired
    ConnectorService connectorService;

    @Autowired
    ObjectMapper mapper;
    
    @Autowired
    ServiceProperties serviceProperties;

    @Override
    public void process(Exchange exchange) throws JsonMappingException, JsonProcessingException {
        EntityEvent event = exchange.getIn().getBody(EntityEvent.class);
        logger.info("Processing entity: {}", event.getEntity());

        List<Connector> connectors = connectorService.getConnectorsByServiceNameAndSourceEntity(event.getService().toLowerCase(), event.getEntity().toString().toLowerCase());

        List<Map<String, Object>> outputMessages = new ArrayList<>();

        for (Connector conn : connectors) {
            String joltSpecJson = conn.getFieldMapper();
            List<Object> joltSpec = mapper.readValue(joltSpecJson, new TypeReference<>() {});
            Chainr chainr = Chainr.fromSpec(joltSpec);
            Object transformed = chainr.transform(event.getPayload().getAttributes());
            
            
            ServiceInfo serviceInfo = serviceProperties.getByName(conn.getDestinationService());

            if(transformed!=null && serviceInfo!=null){
                
                TransformedEventPayload payload = TransformedEventPayload.builder()
                .connectorInfo(new ConnectorInfo(conn.getId().toString(),
                                                conn.getSourceService(), 
                                                conn.getDestinationService(),
                                                conn.getSourceEntity(), 
                                                conn.getDestinationEntity()))
                .attributes((Map<String, Object>)transformed).build();
                event.setTransformedPayload(payload);
                
                Map<String, Object> message = new HashMap<>();
                message.put("payload", event);
                message.put("topic", serviceInfo.getReverseSyncTopic());
                outputMessages.add(message);
            }
        }

        exchange.getIn().setBody(outputMessages);
    }
}