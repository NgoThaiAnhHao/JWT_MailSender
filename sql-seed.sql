INSERT INTO user_types(user_type_role) VALUES
    ('ADMIN'),
    ('JOB_SEEKER'),
    ('RECRUITER');

INSERT INTO users(email, password, enabled, provider, user_type) VALUES
    ('admin@gmail.com', '$2a$12$iVka3K0H2cfD7XodVnfcJe53E11Dd75OL2ANK534OmCXTqvaQ6qJe', 1, 'LOCAL', 1);