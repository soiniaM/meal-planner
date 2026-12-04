package com.backend.meal.planner.dto.ai.mealplan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MealPlanChatRequest(

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 5000, message = "Message is too long")
    String message,
    String conversationId

) {}