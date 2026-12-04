package com.backend.meal.planner.dto.response;

import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public record ExpenditureHistoryResponse(
        Page<GroceryExpenseResponse> expenses,
        List<WeeklyExpenseResponse> weeklyExpenses,
        BigDecimal averageWeeklyExpense
) {}