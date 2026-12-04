package com.backend.meal.planner.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GroceryExpenseResponse(
        Long expenseId,
        Long ingredientId,
        String ingredientName,
        BigDecimal quantity,
        String unit,
        BigDecimal price,
        LocalDate purchaseDate
) {}
