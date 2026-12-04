package com.backend.meal.planner.dto.response;

import java.math.BigDecimal;

public record ShoppingListItemResponse(
        Long ingredientId,
        String name,
        BigDecimal requiredQuantity,
        String unit
) {}