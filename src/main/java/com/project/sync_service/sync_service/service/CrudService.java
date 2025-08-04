package com.project.sync_service.sync_service.service;

import java.util.List;

import com.project.sync_service.sync_service.dto.EntityDto;

public interface CrudService {
    EntityDto create(EntityDto entity);
    List<EntityDto> getAll();
    EntityDto getById(Long id);
    EntityDto update(Long id, EntityDto entity);
    void delete(Long id);
}
