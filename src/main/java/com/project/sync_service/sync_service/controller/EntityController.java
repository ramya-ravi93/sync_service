package com.project.sync_service.sync_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.sync_service.sync_service.dto.EntityDto;
import com.project.sync_service.sync_service.service.EntityServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/v1/entities")
public class EntityController {

    @Autowired
    private EntityServiceImpl service;

    @PostMapping
    public ResponseEntity<EntityDto> create(@RequestBody EntityDto dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<EntityDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityDto> update(@PathVariable Long id, @RequestBody EntityDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
