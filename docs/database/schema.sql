-- Musanid Smart IT Helpdesk - MySQL 8 schema
-- Hibernate creates the same tables automatically (ddl-auto=update);
-- this script is provided for review and for manual setup.

CREATE DATABASE IF NOT EXISTS musanid CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE musanid;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(80)  NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,          -- BCrypt hash, never the plain password
    role          VARCHAR(20)  NOT NULL,          -- EMPLOYEE | TECHNICIAN | ADMIN
    department    VARCHAR(60),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6)  NOT NULL,
    CONSTRAINT chk_users_role CHECK (role IN ('EMPLOYEE', 'TECHNICIAN', 'ADMIN'))
);

CREATE TABLE tickets (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(120)  NOT NULL,
    description     VARCHAR(2000) NOT NULL,
    location        VARCHAR(80),
    affected_users  INT           NOT NULL DEFAULT 1,
    category        VARCHAR(20)   NOT NULL,       -- predicted by the AI classifier
    ai_confidence   DOUBLE        NOT NULL,
    priority        VARCHAR(20)   NOT NULL,       -- LOW | MEDIUM | HIGH | CRITICAL
    priority_reason VARCHAR(200),
    status          VARCHAR(20)   NOT NULL,       -- OPEN | IN_PROGRESS | RESOLVED | CLOSED
    created_by_id   BIGINT        NOT NULL,
    assigned_to_id  BIGINT,
    resolution_note VARCHAR(1000),
    created_at      DATETIME(6)   NOT NULL,
    updated_at      DATETIME(6)   NOT NULL,
    resolved_at     DATETIME(6),
    CONSTRAINT fk_ticket_creator  FOREIGN KEY (created_by_id)  REFERENCES users (id),
    CONSTRAINT fk_ticket_assignee FOREIGN KEY (assigned_to_id) REFERENCES users (id),
    CONSTRAINT chk_affected CHECK (affected_users BETWEEN 1 AND 5000),
    INDEX idx_ticket_status (status),
    INDEX idx_ticket_creator (created_by_id)
);

CREATE TABLE comments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id  BIGINT        NOT NULL,
    author_id  BIGINT        NOT NULL,
    body       VARCHAR(1000) NOT NULL,
    created_at DATETIME(6)   NOT NULL,
    CONSTRAINT fk_comment_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id),
    CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE ticket_history (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id   BIGINT       NOT NULL,
    actor_id    BIGINT       NOT NULL,
    action      VARCHAR(40)  NOT NULL,            -- CREATED | ASSIGNED | STATUS_CHANGED | RECLASSIFIED
    from_status VARCHAR(20),
    to_status   VARCHAR(20),
    details     VARCHAR(300),
    created_at  DATETIME(6)  NOT NULL,
    CONSTRAINT fk_history_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id),
    CONSTRAINT fk_history_actor  FOREIGN KEY (actor_id)  REFERENCES users (id)
);

CREATE TABLE knowledge_articles (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    title    VARCHAR(120)  NOT NULL,
    content  VARCHAR(2000) NOT NULL,
    category VARCHAR(20)   NOT NULL
);
