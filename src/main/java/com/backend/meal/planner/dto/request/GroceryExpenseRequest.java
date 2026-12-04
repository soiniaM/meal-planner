package com.backend.meal.planner.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GroceryExpenseRequest(

        @NotNull
        @Positive
        Long ingredientId,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal quantity,

        @NotBlank
        String unit,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal price,

        @NotNull
        LocalDate purchaseDate

) {}
