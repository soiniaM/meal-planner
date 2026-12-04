package com.backend.meal.planner.dto.ai.mealplan;

import com.backend.meal.planner.dto.ChatStatus;
import com.backend.meal.planner.dto.ai.MealPlanRequirements;

public record MealPlanChatResponse(

    String conversationId,

    ChatStatus status,

    String assistantMessage,

    MealPlanRequirements requirements,

    MealPlanResponse mealPlan

) {}