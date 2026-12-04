CREATE TABLE IF NOT EXISTS grocery_expenses (
                                  id BIGSERIAL PRIMARY KEY,
                                  ingredient_id BIGINT NOT NULL,
                                  quantity DECIMAL(10, 2) NOT NULL
                                      CHECK (quantity > 0),
                                  unit VARCHAR(50) NOT NULL,
                                  total_price DECIMAL(10, 2) NOT NULL
                                      CHECK (total_price >= 0),
                                  purchase_date DATE NOT NULL,

                                  CONSTRAINT fk_expenses_ingredient
                                      FOREIGN KEY (ingredient_id)
                                          REFERENCES ingredients(id)
);