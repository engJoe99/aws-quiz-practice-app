CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE questions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    display_id BIGINT UNIQUE,
    text VARCHAR(1000) NOT NULL UNIQUE
);

CREATE TABLE choices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    text VARCHAR(500) NOT NULL,
    question_id BIGINT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    CONSTRAINT fk_choices_question FOREIGN KEY (question_id) REFERENCES questions (id)
);

CREATE TABLE quiz_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    score INT NOT NULL,
    total_questions INT NOT NULL,
    percentage DOUBLE NOT NULL,
    submitted_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_attempt_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE user_answers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_choice_id BIGINT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    CONSTRAINT fk_answer_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id),
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions (id),
    CONSTRAINT fk_answer_choice FOREIGN KEY (selected_choice_id) REFERENCES choices (id)
);

