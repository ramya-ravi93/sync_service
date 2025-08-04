package com.project.sync_service.sync_service.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.sync_service.sync_service.repository.EntityRepository;
import com.project.sync_service.sync_service.service.producers.EntityProducer;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY;
import com.project.sync_service.sync_service.util.GlobalConstants.ENTITY_ACTION;
import com.project.sync_service.sync_service.entity.UserEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.sync_service.sync_service.dto.EntityDto;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EntityServiceImpl implements CrudService {

    @Autowired
    private EntityRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    EntityProducer entityProducer;

    @Override
    public EntityDto create(EntityDto dto) {
        UserEntity entity = toEntity(dto);
        EntityDto response = toDto(repository.save(entity));
        entityProducer.sendUserEntityCreatedMessage( ENTITY.USER, ENTITY_ACTION.CREATE, response);
        return response;
    }

    @Override
    public EntityDto getById(Long id) {
        UserEntity entity = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));
        return toDto(entity);
    }

    @Override
    public List<EntityDto> getAll() {
        return repository.findAll()
            .stream().map(this::toDto)
            .collect(Collectors.toList());
    }

    @Override
    public EntityDto update(Long id, EntityDto dto) {
        UserEntity entity = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));
        entity.setFirstName(dto.getFirstName());
      entity.setEmail(dto.getEmail());
        return toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private EntityDto toDto(UserEntity entity) {
        return objectMapper.convertValue(entity, EntityDto.class);
    }

    private UserEntity toEntity(EntityDto dto) {
        return objectMapper.convertValue(dto, UserEntity.class);
    }
}
