package com.backend.meal.planner.mapper;

import com.backend.meal.planner.dto.request.RecipeRequest;
import com.backend.meal.planner.dto.response.IngredientResponse;
import com.backend.meal.planner.dto.response.RecipeResponse;
import com.backend.meal.planner.model.Ingredient;
import com.backend.meal.planner.model.Recipe;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RecipeMapper {

    public Recipe toEntity(RecipeRequest request) {

        Recipe recipe = new Recipe();

        recipe.setName(request.name());
        recipe.setDescription(request.description());
        recipe.setServings(request.servings());

        if (request.ingredients() != null) {
            request.ingredients().forEach(ingredientRequest -> {

                Ingredient ingredient = new Ingredient();

                ingredient.setName(ingredientRequest.name());
                ingredient.setQuantity(ingredientRequest.quantity());
                ingredient.setUnit(ingredientRequest.unit());

                recipe.addIngredient(ingredient);
            });
        }

        return recipe;
    }

    public RecipeResponse toResponse(Recipe recipe) {

        Set<IngredientResponse> ingredients =
                recipe.getIngredients()
                        .stream()
                        .map(ingredient -> new IngredientResponse(
                                ingredient.getIngredientId(),
                                ingredient.getName(),
                                ingredient.getQuantity(),
                                ingredient.getUnit()
                        ))
                        .collect(Collectors.toSet());

        return new RecipeResponse(
                recipe.getRecipeId(),
                recipe.getName(),
                recipe.getDescription(),
                recipe.getServings(),
                ingredients
        );
    }

    public void updateEntity(
            Recipe recipe,
            RecipeRequest request) {

        recipe.setName(request.name());
        recipe.setDescription(request.description());
        recipe.setServings(request.servings());

        recipe.clearIngredients();

        if (request.ingredients() != null) {
            request.ingredients().forEach(ingredientRequest -> {

                Ingredient ingredient = new Ingredient();

                ingredient.setName(ingredientRequest.name());
                ingredient.setQuantity(ingredientRequest.quantity());
                ingredient.setUnit(ingredientRequest.unit());

                recipe.addIngredient(ingredient);
            });
        }
    }
}

