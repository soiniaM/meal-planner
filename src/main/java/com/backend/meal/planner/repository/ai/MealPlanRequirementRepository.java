package com.backend.meal.planner.repository.ai;

import com.backend.meal.planner.dto.ai.mealplan.MealPlanRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MealPlanRequirementRepository
        extends JpaRepository<MealPlanRequirement, Long> {

    Optional<MealPlanRequirement> findByConversationId(UUID conversationId);
}