CREATE SEQUENCE member_sequence START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE membership_plan_sequence START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE membership_sequence START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE payment_sequence START WITH 1 INCREMENT BY 50;

CREATE TABLE member (
    id BIGINT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    birth_date DATE,
    home_street VARCHAR(150),
    home_city VARCHAR(100),
    home_state VARCHAR(100),
    home_postal_code VARCHAR(20),
    home_country VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_member_email UNIQUE (email)
);

CREATE TABLE membership_plan (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    duration_months INTEGER NOT NULL,
    price_amount NUMERIC(10, 2) NOT NULL,
    price_currency VARCHAR(3) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_plan_duration CHECK (duration_months > 0),
    CONSTRAINT chk_plan_price CHECK (price_amount >= 0)
);

CREATE TABLE membership (
    id BIGINT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_membership_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_membership_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(id),
    CONSTRAINT chk_membership_dates CHECK (end_date >= start_date)
);

CREATE TABLE payment (
    id BIGINT PRIMARY KEY,
    membership_id BIGINT NOT NULL,
    amount NUMERIC(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    paid_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_payment_membership FOREIGN KEY (membership_id) REFERENCES membership(id),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0)
);

CREATE TABLE member_profile (
    member_id BIGINT PRIMARY KEY,
    emergency_contact VARCHAR(150),
    CONSTRAINT fk_member_profile_member FOREIGN KEY (member_id) REFERENCES member(id)
);

-- Chapter 4 cleanup example table for bulk delete recipes.
CREATE SEQUENCE login_session_sequence START WITH 1 INCREMENT BY 50;

CREATE TABLE login_session (
    id BIGINT PRIMARY KEY,
    email VARCHAR(150) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL
);
