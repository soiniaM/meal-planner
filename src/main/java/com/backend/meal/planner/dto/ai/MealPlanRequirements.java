package com.backend.meal.planner.dto.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MealPlanRequirements(

    @NotNull
    @Min(1)
    @Max(14)
    Integer numberOfDays,

    Boolean healthy,

    Boolean lowCarb,

    String dietaryPreference,

    Boolean highProtein,

    Boolean databaseRecipesOnly,

    @NotNull
    @Min(1)
    @Max(3)
    Integer mealsPerDay,

    List<String> excludedIngredients,

    List<String> additionalPreferences
) {}