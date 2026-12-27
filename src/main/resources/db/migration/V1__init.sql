-- Initial relational schema for QR Attendants (PostgreSQL)
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    user_code   INTEGER NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        INTEGER NOT NULL,
    level       INTEGER,
    logged_in   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP(6) WITH TIME ZONE,
    updated_at  TIMESTAMP(6) WITH TIME ZONE
);

CREATE TABLE materials (
    id            BIGSERIAL PRIMARY KEY,
    material_code INTEGER NOT NULL UNIQUE,
    name          VARCHAR(255) NOT NULL,
    code          VARCHAR(255) NOT NULL,
    level         INTEGER NOT NULL,
    created_at    TIMESTAMP(6) WITH TIME ZONE,
    updated_at    TIMESTAMP(6) WITH TIME ZONE
);

CREATE TABLE topics (
    id          BIGSERIAL PRIMARY KEY,
    topic_code  VARCHAR(255),
    name        VARCHAR(255) NOT NULL,
    qr          VARCHAR(255) NOT NULL,
    material_id BIGINT NOT NULL REFERENCES materials(id),
    created_at  TIMESTAMP(6) WITH TIME ZONE,
    updated_at  TIMESTAMP(6) WITH TIME ZONE,
    CONSTRAINT uk_topic_name_material UNIQUE (name, material_id)
);

CREATE TABLE student_materials (
    student_id  BIGINT NOT NULL REFERENCES users(id),
    material_id BIGINT NOT NULL REFERENCES materials(id),
    assigned_at TIMESTAMP(6) WITH TIME ZONE,
    PRIMARY KEY (material_id, student_id)
);

CREATE TABLE doctor_materials (
    doctor_id   BIGINT NOT NULL REFERENCES users(id),
    material_id BIGINT NOT NULL REFERENCES materials(id),
    assigned_at TIMESTAMP(6) WITH TIME ZONE,
    PRIMARY KEY (doctor_id, material_id)
);

CREATE TABLE student_attendance (
    id              BIGSERIAL PRIMARY KEY,
    student_id      BIGINT NOT NULL REFERENCES users(id),
    topic_id        BIGINT NOT NULL REFERENCES topics(id),
    subject         VARCHAR(255),
    attendance_date VARCHAR(255),
    student_qr_id   VARCHAR(255),
    attended_at     TIMESTAMP(6) WITH TIME ZONE,
    CONSTRAINT uk_attendance_student_topic UNIQUE (student_id, topic_id)
);

CREATE INDEX idx_users_role_level ON users (role, level);
CREATE INDEX idx_topics_material_id ON topics (material_id);
CREATE INDEX idx_student_materials_student_id ON student_materials (student_id);
CREATE INDEX idx_doctor_materials_material_id ON doctor_materials (material_id);
CREATE INDEX idx_attendance_student_id ON student_attendance (student_id);
CREATE INDEX idx_attendance_topic_id ON student_attendance (topic_id);
