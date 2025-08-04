package com.project.sync_service.sync_service.dto;

import java.time.OffsetDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimestampDto {
    protected OffsetDateTime createdAt;
    protected OffsetDateTime updatedAt;
}
