package com.backend.meal.planner.controller;

import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatRequest;
import com.backend.meal.planner.dto.ai.ApiResponse;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatResponse;
import com.backend.meal.planner.service.ai.IAIMealPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/generate")
@RequiredArgsConstructor
public class AIChatController {

    private final IAIMealPlanService aiMealPlannerService;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<MealPlanChatResponse>> generateMealPlan(
            @Valid @RequestBody MealPlanChatRequest request) {

        MealPlanChatResponse response =
                aiMealPlannerService.generate(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Request processed successfully",
                        response
                )
        );
    }
}