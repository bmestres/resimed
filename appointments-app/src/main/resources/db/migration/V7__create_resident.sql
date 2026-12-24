CREATE TABLE resident(
    id UUID NOT NULL,
    care_home_id UUID NOT NULL,
    reference VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_resident PRIMARY KEY (id),
    CONSTRAINT fk_resident_care_home FOREIGN KEY (care_home_id) REFERENCES care_home(id),
    CONSTRAINT uk_resident_care_home_id_reference UNIQUE(care_home_id, reference)
);