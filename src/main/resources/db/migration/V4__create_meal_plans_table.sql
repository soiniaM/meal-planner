CREATE TABLE IF NOT EXISTS meal_plans (
                            id BIGSERIAL PRIMARY KEY,
                            recipe_id BIGINT NOT NULL,
                            meal_date DATE NOT NULL,
                            meal_type VARCHAR(30) NOT NULL,

                            CONSTRAINT fk_meal_plans_recipe
                                FOREIGN KEY (recipe_id)
                                    REFERENCES recipes(id),

                            CONSTRAINT fk_meal_plans_meal_type
                                FOREIGN KEY (meal_type)
                                    REFERENCES meal_types(name),

                            CONSTRAINT uk_meal_plan_date_type
                                UNIQUE (meal_date, meal_type)
);