package com.project.sync_service.sync_service.dto;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class EntityDto extends TimestampDto {
    private Long id;
    private Long accountId;
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private int status;
    private Map<String, String> customFields;
    private int version;

}