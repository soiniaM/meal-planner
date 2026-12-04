package com.backend.meal.planner.model.ai;

import jakarta.validation.constraints.NotBlank;

public record PlannedMeal(

        @NotBlank
        String mealType,

        @NotBlank
        Long recipeId,

        @NotBlank
        String recipeName,

        String description
) {}