CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_role (
    user_id BIGINT NOT NULL,
    role_name VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_name),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES app_user(id)
);

INSERT INTO app_user (username, password_hash, display_name, enabled)
SELECT 'applicant01', '$2y$10$.vIy1Iw4eijI5QGYFk6tbOZNdJ4BysXbWfmV4A.Yf.pxK0DhQsAS2', '投保專員一號', 1
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE username = 'applicant01'
);

INSERT INTO app_user (username, password_hash, display_name, enabled)
SELECT 'reviewer01', '$2y$10$FxowvHgm8tcWfsbQcjoBIuwwU55piq1XSC/tcowB5s/vVZL0J7pdS', '核保主管一號', 1
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE username = 'reviewer01'
);

INSERT INTO user_role (user_id, role_name)
SELECT id, 'APPLICANT'
FROM app_user
WHERE username = 'applicant01'
  AND NOT EXISTS (
    SELECT 1 FROM user_role WHERE user_id = app_user.id AND role_name = 'APPLICANT'
);

INSERT INTO user_role (user_id, role_name)
SELECT id, 'REVIEWER'
FROM app_user
WHERE username = 'reviewer01'
  AND NOT EXISTS (
    SELECT 1 FROM user_role WHERE user_id = app_user.id AND role_name = 'REVIEWER'
);