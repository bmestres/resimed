ALTER TABLE user_account
    ADD COLUMN keycloak_user_id VARCHAR(255);

ALTER TABLE user_account
    ADD CONSTRAINT uk_user_account_keycloak_user_id UNIQUE (keycloak_user_id);
