CREATE TABLE app_user (
                          id            BIGSERIAL    PRIMARY KEY,
                          username      VARCHAR(64)  NOT NULL UNIQUE,
                          password_hash VARCHAR(100) NOT NULL,
                          enabled       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE user_role (
                           user_id BIGINT      NOT NULL REFERENCES app_user (id),
                           role    VARCHAR(32) NOT NULL,
                           PRIMARY KEY (user_id, role)
);

INSERT INTO app_user (username, password_hash) VALUES
                                                   ('student', '{bcrypt}$2y$10$DPGSYM/N6f7XNoWl9U0HXOkLmSJVuOFX8FlgLF3XrEaxYCKbZWjPi'),
                                                   ('admin',   '{bcrypt}$2y$10$VS.Jj.8LntmXFCuAMqapj.9CG7GF1nEC9MEpXEj.QpvKXsyc806Sy');

INSERT INTO user_role (user_id, role)
SELECT id, 'STUDENT' FROM app_user WHERE username = 'student';

INSERT INTO user_role (user_id, role)
SELECT id, 'ADMIN' FROM app_user WHERE username = 'admin';