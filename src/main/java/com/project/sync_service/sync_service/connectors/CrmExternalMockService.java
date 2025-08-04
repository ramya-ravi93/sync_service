package com.project.sync_service.sync_service.connectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class CrmExternalMockService implements ExternalService {

    private static final Logger logger = LoggerFactory.getLogger(CrmExternalMockService.class);
    
    private final Map<String, Map> dataById = new ConcurrentHashMap<>();
    private final Map<String, Map> dataByName = new ConcurrentHashMap<>();

    private static int counter=1;

    @Autowired
    ObjectMapper objectMapper;

    public Optional<Map> getById(String id) {
        return Optional.ofNullable(dataById.get(id));
    }

    public Optional<Map> getByLookup(String key, String name) {
        return Optional.ofNullable(dataByName.get(name));
    }

    public ResponseEntity<String> insert(Map map) {
        map.put("id", counter++);
        String name = getField(map, "name");
        String id = getField(map, "id");

        if (id != null) dataById.put(id, map);
        if (name != null) dataByName.put(name, map);
        logger.info("Successfully synced to external System: {}, received payload: {}", id, writeAString(map));

        return ResponseEntity.status(HttpStatus.CREATED).body(writeAString(map));
    }

    public ResponseEntity<String> update(String id, Map map) {
        String name = getField(map, "name");

        if (id != null && dataById.containsKey(id)) {
            Map oldData = dataById.get(id);
            dataById.put(id, map);
            
            dataByName.remove(getField(oldData, "name"));
            if (name != null) dataByName.put(name, map);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Given ID not found");
        }
       
        return ResponseEntity.status(HttpStatus.OK).body(writeAString(map));
    }

    public void deleteById(String id) {
        Map removed = dataById.remove(id);
        if (removed != null && removed.containsKey("name")) {
            String name = removed.get("name").toString();
            dataByName.remove(name);
        }
    }

    public List<Map> listAll() {
        return new ArrayList<>(dataById.values());
    }

    private String getField(Map map, String fieldName) {
        return map.containsKey(fieldName) ? map.get(fieldName).toString() : null;
    }

    private String writeAString(Map map){
        try {
           return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return null;
    }
}