package com.project.sync_service.sync_service.etl.routes;

import java.util.Map;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.project.sync_service.sync_service.config.KafkaTopics;
import com.project.sync_service.sync_service.dto.EntityEvent;

@Component
public class EntitySyncRoute extends RouteBuilder {

    KafkaTopics kafkaTopics;


    public EntitySyncRoute(KafkaTopics kafkaTopics) {
      this.kafkaTopics = kafkaTopics;
    }

    @Override
    public void configure() throws Exception {
        from("kafka:"+kafkaTopics.ENTITY_SYNC_TOPIC+"?brokers={{spring.kafka.bootstrap-servers}}")
            .routeId("entity-sync")
            .log("Received message: ${body}")
            .unmarshal().json(JsonLibrary.Jackson, EntityEvent.class)
            .process("entitySyncProcessor")
            .split(body())
                .process(exchange -> {
                    Map<String, Object> part = exchange.getIn().getBody(Map.class);
                    Object body = part.get("payload");
                    String topic = (String) part.get("topic");

                    exchange.getIn().setBody(body);
                    exchange.getIn().setHeader("kafka.TOPIC", topic);
                })
                .marshal().json(JsonLibrary.Jackson)
                .toD("kafka:${header.kafka.TOPIC}?brokers={{spring.kafka.bootstrap-servers}}")
                .log("Sent to topic: ${header.kafka.TOPIC}");
    }
}