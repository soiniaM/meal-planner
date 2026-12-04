package com.backend.meal.planner.dto.response;

import com.backend.meal.planner.model.MealType;

import java.time.LocalDate;

public record MealPlanResponse(
    Long id,
    LocalDate date,
    Long recipeId,
    String recipeName,
    MealType mealType
) {}