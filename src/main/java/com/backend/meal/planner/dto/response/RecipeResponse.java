package com.backend.meal.planner.dto.response;

import java.util.Set;

public record RecipeResponse(

    Long recipeId,

    String name,

    String description,

    int servings,

    Set<IngredientResponse> ingredients

) {}