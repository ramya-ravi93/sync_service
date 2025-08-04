package com.project.sync_service.sync_service.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.project.sync_service.sync_service.entity.UserEntity;

public interface EntityRepository extends JpaRepository<UserEntity, Long> {
}
