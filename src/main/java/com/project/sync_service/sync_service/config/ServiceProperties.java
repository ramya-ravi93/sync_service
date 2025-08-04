package com.project.sync_service.sync_service.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "services")
public class ServiceProperties {
    private Map<String, ServiceInfo> serviceMap = new HashMap<>();

    public ServiceInfo getByName(String name) {
       return serviceMap.get(name);
    }

    @Getter
    @Setter
    public static class ServiceInfo {
        private String type;
        private String sinkSrcTopic;
        private String reverseSyncTopic;
    }
}