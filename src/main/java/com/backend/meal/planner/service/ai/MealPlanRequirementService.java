package com.backend.meal.planner.service.ai;

import com.backend.meal.planner.dto.ai.MealPlanRequirements;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanRequirement;
import com.backend.meal.planner.model.ai.Conversation;
import com.backend.meal.planner.repository.ai.MealPlanRequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MealPlanRequirementService {

    private final MealPlanRequirementRepository repository;

    public Optional<MealPlanRequirement> findByConversation(
            UUID conversationId) {

        return repository.findByConversationId(conversationId);
    }

    public MealPlanRequirement save(
            Conversation conversation,
            MealPlanRequirements requirements) {

        MealPlanRequirement entity = repository
                .findByConversationId(conversation.getId())
                .orElseGet(() -> {
                    MealPlanRequirement newEntity =
                            new MealPlanRequirement();

                    newEntity.setConversation(conversation);

                    return newEntity;
                });

        entity.setNumberOfDays(requirements.numberOfDays());
        entity.setHealthy(requirements.healthy());
        entity.setLowCarb(requirements.lowCarb());
        entity.setDietaryPreference(requirements.dietaryPreference());
        entity.setHighProtein(requirements.highProtein());
        entity.setDatabaseRecipesOnly(
                requirements.databaseRecipesOnly()
        );
        entity.setMealsPerDay(requirements.mealsPerDay());

        entity.getExcludedIngredients().clear();
        entity.getExcludedIngredients().addAll(
                requirements.excludedIngredients()
        );

        entity.getAdditionalPreferences().clear();
        entity.getAdditionalPreferences().addAll(
                requirements.additionalPreferences()
        );

        return repository.save(entity);
    }
}