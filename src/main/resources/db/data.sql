

insert into application (source_service, destination_service, enabled) values ('sync-service', 'crm-service', true);

insert into connectors (application_id, source_entity, destination_entity , enabled, source_service, destination_service, field_mapper ) values (1, 'user', 'user', true,'sync-service', 'crm-service',  $$[{ "operation": "shift", "spec": { "email": "email", "first_name": "name" , "mobile_number": "phone_number", "id": "fields.cf_internal_service_id", "version": "fields.cf_internal_service_version"}}]$$)