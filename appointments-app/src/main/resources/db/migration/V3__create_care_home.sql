CREATE TABLE care_home (
    id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    active BOOL NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_care_home PRIMARY KEY (id),
    CONSTRAINT uk_care_home_name UNIQUE (name)
);