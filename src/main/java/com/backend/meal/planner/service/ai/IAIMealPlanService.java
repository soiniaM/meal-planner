package com.backend.meal.planner.service.ai;

import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatRequest;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatResponse;

public interface IAIMealPlanService {

    MealPlanChatResponse generate(MealPlanChatRequest request);
}
