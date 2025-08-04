package com.project.sync_service.sync_service.connectors;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;

public interface ExternalService {
    
    //Get by Identifier
    public Optional<Map> getById(String id);

    //Get by Lookup
    public Optional<Map> getByLookup(String key, String name);


    public ResponseEntity<String> insert(Map map);

    public ResponseEntity<String> update(String id, Map map);

    public void deleteById(String id) ;

    public List<Map> listAll();
}
