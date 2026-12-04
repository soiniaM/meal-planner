CREATE TABLE IF NOT EXISTS recipes (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         description TEXT,
                         servings INTEGER NOT NULL
);