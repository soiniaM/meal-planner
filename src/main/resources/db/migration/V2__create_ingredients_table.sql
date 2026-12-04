CREATE TABLE IF NOT EXISTS ingredients (
                             id BIGSERIAL PRIMARY KEY,
                             name VARCHAR(255) NOT NULL,
                             quantity DECIMAL(10, 2) NOT NULL,
                             unit VARCHAR(50) NOT NULL,
                             recipe_id BIGINT NOT NULL,

                             CONSTRAINT fk_ingredient_recipe
                                 FOREIGN KEY (recipe_id)
                                     REFERENCES recipes(id)
                                     ON DELETE CASCADE
);