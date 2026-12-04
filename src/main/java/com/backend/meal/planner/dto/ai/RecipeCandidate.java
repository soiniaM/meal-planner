package com.backend.meal.planner.dto.ai;

import java.util.List;

public record RecipeCandidate(
        Long recipeId,
        String name
) {}