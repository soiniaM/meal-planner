CREATE INDEX  IF NOT EXISTS  idx_ingredients_recipe_id
    ON ingredients(recipe_id);

CREATE INDEX  IF NOT EXISTS  idx_meal_plans_recipe_id
    ON meal_plans(recipe_id);

CREATE INDEX  IF NOT EXISTS  idx_meal_plans_date
    ON meal_plans(meal_date);

CREATE INDEX  IF NOT EXISTS  idx_expenses_purchase_date
    ON grocery_expenses(purchase_date);

CREATE INDEX  IF NOT EXISTS  idx_expenses_ingredient_id
    ON grocery_expenses(ingredient_id);