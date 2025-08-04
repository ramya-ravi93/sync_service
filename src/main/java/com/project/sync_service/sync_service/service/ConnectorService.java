
package com.project.sync_service.sync_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.sync_service.sync_service.entity.Connector;
import com.project.sync_service.sync_service.repository.ConnectorRepository;


@Service
public class ConnectorService {

   @Autowired
   ConnectorRepository repository;

   public List<Connector> getConnectorsByServiceNameAndSourceEntity(String serviceName, String sourceEntity) {
    return repository.findBySourceServiceAndSourceEntity(serviceName, sourceEntity);
   }

}
