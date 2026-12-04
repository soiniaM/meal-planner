package com.backend.meal.planner.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record RecipeRequest(

    @NotBlank(message = "Recipe name is required")
    String name,

    String description,

    @Min(value = 1, message = "Servings must be at least 1")
    int servings,

    @Valid
    Set<IngredientRequest> ingredients

) {}