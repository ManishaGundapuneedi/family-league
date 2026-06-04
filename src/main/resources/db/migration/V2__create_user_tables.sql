-- user is a reserved word in PostgreSQL — must be quoted
CREATE TABLE "user" (
    id              BIGSERIAL    PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    avatar_name     VARCHAR(100),
    profile_pic_url VARCHAR(500),
    is_deleted      BOOLEAN      NOT NULL DEFAULT false,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT
);

CREATE TABLE user_role (
    id      BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES "user"(id),
    role_id BIGINT NOT NULL REFERENCES role(id),
    UNIQUE (user_id, role_id)
);
