package com.backend.meal.planner.dto.response;

import java.math.BigDecimal;

public record IngredientResponse(

    Long ingredientId,

    String name,

    BigDecimal quantity,

    String unit

) {}