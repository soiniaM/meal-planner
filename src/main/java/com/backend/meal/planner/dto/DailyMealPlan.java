package com.backend.meal.planner.dto;

import com.backend.meal.planner.model.ai.PlannedMeal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record DailyMealPlan(
        @NotNull
        LocalDate date,

        @NotEmpty
        @Valid
    List<PlannedMeal> meals
) {}
