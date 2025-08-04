CREATE TABLE user_entities (
    id BIGSERIAL PRIMARY KEY,
    account_id        BIGINT NOT NULL,
    first_name        VARCHAR(100),
    last_name         VARCHAR(100),
    email             VARCHAR(150),
    mobile_number     VARCHAR(20),
    status            VARCHAR(50),
    
    custom_fields     JSONB,

    created_at        TIMESTAMP DEFAULT now(),
    updated_at        TIMESTAMP DEFAULT now(),
    system_created_at TIMESTAMP DEFAULT now(),
    system_updated_at TIMESTAMP DEFAULT now(),

    version           INTEGER DEFAULT 1
);


CREATE TABLE application (
    id BIGSERIAL PRIMARY KEY,
    source_service TEXT NOT NULL,
    destination_service TEXT NOT NULL,
    created_by TIMESTAMP DEFAULT now(),
    updated_by TIMESTAMP DEFAULT now(),
    enabled BOOLEAN DEFAULT true
);

CREATE UNIQUE INDEX source_destination on application (source_service, destination_service);

CREATE TABLE connectors (
    id BIGSERIAL PRIMARY KEY ,
    application_id BIGINT NOT NULL REFERENCES application(id) ON DELETE CASCADE,
    source_service TEXT NOT NULL,
    destination_service TEXT NOT NULL,
    source_entity TEXT NOT NULL,
    destination_entity TEXT NOT NULL,
    enabled BOOLEAN DEFAULT true,
    field_mapper JSONB,
    sync_type VARCHAR(50),
    created_by TIMESTAMP DEFAULT now(),
    updated_by TIMESTAMP DEFAULT now()
);

CREATE UNIQUE INDEX source_destination on connectors (application_id, source_entity, destination_entity);


CREATE TABLE workflow (
    id BIGSERIAL PRIMARY KEY,
    connector_id BIGINT NOT NULL REFERENCES connectors(id) ON DELETE CASCADE,
    application_id BIGINT NOT NULL REFERENCES application(id) ON DELETE CASCADE,
    action TEXT NOT NULL,
    conditions JSONB,
    enabled BOOLEAN DEFAULT true,
    created_by TIMESTAMP DEFAULT now(),
    updated_by TIMESTAMP DEFAULT now()
);

CREATE TABLE sync_status (
    source_service         TEXT,
    destination_service    TEXT,
    source_entity          TEXT,
    destination_entity     TEXT,
    connection_id          TEXT NOT NULL,
    source_id              TEXT,
    destination_id         TEXT,
    source_updated_at      TIMESTAMP,
    destination_updated_at TIMESTAMP,
    latest_sync_at         TIMESTAMP,
    latest_sync_status     TEXT,
    latest_sync_type       TEXT,
    created_at             TIMESTAMP DEFAULT now(),
    updated_at             TIMESTAMP DEFAULT now(),
    PRIMARY KEY (connection_id, source_id)
) PARTITION BY HASH (connection_id);


CREATE TABLE sync_status_p0 PARTITION OF sync_status FOR VALUES WITH (MODULUS 4, REMAINDER 0);
CREATE TABLE sync_status_p1 PARTITION OF sync_status FOR VALUES WITH (MODULUS 4, REMAINDER 1);
CREATE TABLE sync_status_p2 PARTITION OF sync_status FOR VALUES WITH (MODULUS 4, REMAINDER 2);
CREATE TABLE sync_status_p3 PARTITION OF sync_status FOR VALUES WITH (MODULUS 4, REMAINDER 3);
