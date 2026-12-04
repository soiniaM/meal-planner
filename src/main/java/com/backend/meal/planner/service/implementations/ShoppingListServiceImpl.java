package com.backend.meal.planner.service.implementations;

import com.backend.meal.planner.dto.response.ShoppingListItemResponse;

import com.backend.meal.planner.exception.InvalidDateRangeException;
import com.backend.meal.planner.model.Ingredient;
import com.backend.meal.planner.model.MealPlan;
import com.backend.meal.planner.repository.MealPlanRepository;
import com.backend.meal.planner.service.interfaces.IShoppingListService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ShoppingListServiceImpl implements IShoppingListService {

    private final MealPlanRepository mealPlanRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShoppingListItemResponse> generateShoppingList(
            LocalDate startDate,
            LocalDate endDate) {

        // 1. Validate date range
        if (startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException(
                    "Start date cannot be after end date."
            );
        }

        // 2. Retrieve meal plans within the date range
        List<MealPlan> mealPlans =
                mealPlanRepository.findByDateBetween(startDate, endDate);

        // 3. Aggregate ingredients
        Map<String, ShoppingListAccumulator> aggregatedIngredients =
                new LinkedHashMap<>();

        for (MealPlan mealPlan : mealPlans) {

            // Get ingredients associated with the planned recipe
            Set<Ingredient> ingredients =
                    mealPlan.getRecipe().getIngredients();

            for (Ingredient ingredient : ingredients) {

                String normalizedName =
                        ingredient.getName().trim().toLowerCase();

                String normalizedUnit =
                        ingredient.getUnit().trim().toLowerCase();

                String key = normalizedName + "|" + normalizedUnit;

                ShoppingListAccumulator accumulator =
                        aggregatedIngredients.computeIfAbsent(
                                key,
                                ignored -> new ShoppingListAccumulator(
                                        ingredient.getIngredientId(),
                                        ingredient.getName(),
                                        normalizedUnit
                                )
                        );

                // 4. Add ingredient quantities
                accumulator.quantity = accumulator.quantity.add(
                        ingredient.getQuantity()
                );
            }
        }

        // 5. Convert aggregated ingredients into response DTOs
        return aggregatedIngredients.values()
                .stream()
                .map(item -> new ShoppingListItemResponse(
                        item.ingredientId,
                        item.name,
                        item.quantity,
                        item.unit
                ))
                .toList();
    }

    // Internal helper for accumulating ingredient quantities
    private static class ShoppingListAccumulator {

        private final Long ingredientId;
        private final String name;
        private final String unit;
        private BigDecimal quantity = BigDecimal.ZERO;

        private ShoppingListAccumulator(
                Long ingredientId,
                String name,
                String unit) {

            this.ingredientId = ingredientId;
            this.name = name;
            this.unit = unit;
        }
    }
}
