CREATE TABLE users (
       user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
       email VARCHAR(255) NOT NULL UNIQUE,
       password VARCHAR(255) NULL,
       provider ENUM('LOCAL', 'GOOGLE') NOT NULL DEFAULT 'LOCAL',
       provider_id VARCHAR(255) NULL,
       enabled BOOLEAN NOT NULL DEFAULT TRUE,
       user_type_id BIGINT NOT NULL,
       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
           ON UPDATE CURRENT_TIMESTAMP,
       CONSTRAINT fk_users_user_type
           FOREIGN KEY (user_type_id)
               REFERENCES user_types(user_type_id)
);