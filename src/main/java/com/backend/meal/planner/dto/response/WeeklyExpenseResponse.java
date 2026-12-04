package com.backend.meal.planner.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeeklyExpenseResponse(
        LocalDate weekStarting,
        BigDecimal total
) {}