package com.project.sync_service.sync_service.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

import com.project.sync_service.sync_service.util.MapToJsonConverter;

import jakarta.persistence.*;


@Entity
@Table(name = "user_entities")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="account_id")
    private Long accountId;

    @Column(name="first_name")
    private String firstName;

    @Column(name="last_name")
    private String lastName;

    @Column(name="email")
    private String email;
     
    @Column(name="mobile_number")
    private String mobileNumber;

    @Column(name="status")
    private int status;

    // @Column(name="custom_fields", columnDefinition = "jsonb")
    // @Convert(converter = MapToJsonConverter.class)
    transient private Map<String, String> customFields;

    @Column(name="version")
    private int version;

}

