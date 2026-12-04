package com.backend.meal.planner.dto.request;

import com.backend.meal.planner.model.MealType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MealPlanRequest(
    @NotNull LocalDate date,
    @NotNull Long recipeId,
    @NotNull MealType mealType
) {}