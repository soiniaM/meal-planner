package com.backend.meal.planner.dto.ai.mealplan;

import com.backend.meal.planner.dto.DailyMealPlan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record MealPlanResponse(
        @NotEmpty
        @Valid
    List<DailyMealPlan> days
) {}


