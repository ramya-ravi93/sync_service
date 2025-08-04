package com.project.sync_service.sync_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.sync_service.sync_service.entity.SyncStatus;
import com.project.sync_service.sync_service.repository.SyncStatusRepository;

@Service
public class SyncStatusService {

    @Autowired
    SyncStatusRepository statusRepository;

    public SyncStatusService(){
    }
    
    public SyncStatus save(SyncStatus syncStatus){
       return statusRepository.save(syncStatus);
    }

     public SyncStatus getByConnectionIdAndSourceId(String connectionId, String sourceId){
       return statusRepository.findByConnectionIdAndSourceId(connectionId, sourceId);
    }
}
