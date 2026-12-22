CREATE TABLE staff (
    id UUID NOT NULL,
    care_home_id UUID NOT NULL,
    user_account_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_staff PRIMARY KEY (id),
    CONSTRAINT fk_staff_care_home FOREIGN KEY (care_home_id) REFERENCES care_home(id),
    CONSTRAINT fk_staff_user_account FOREIGN KEY (user_account_id) REFERENCES user_account(id),
    CONSTRAINT uk_staff_user_account_id UNIQUE (user_account_id)
);