package com.backend.meal.planner.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record IngredientRequest(

    @NotBlank(message = "Ingredient name is required")
    String name,

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.01")
    BigDecimal quantity,

    @NotBlank(message = "Unit is required")
    String unit

) {}