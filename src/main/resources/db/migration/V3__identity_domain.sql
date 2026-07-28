-- Identity/auth domain. New authentication root ("users") kept separate from
-- the existing "students" table -- students, teachers, parents, admins all
-- link to a user_id rather than students gaining login fields it never had.
-- See docs/AUTHENTICATION.md.

-- User.java (com.smart.tutor.identity.model)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    student_id BIGINT,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INT NOT NULL DEFAULT 0,
    last_login_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_users_student FOREIGN KEY (student_id) REFERENCES students (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_student_id ON users (student_id);
