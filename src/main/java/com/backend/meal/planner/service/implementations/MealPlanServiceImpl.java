package com.backend.meal.planner.service.implementations;

import com.backend.meal.planner.dto.request.MealPlanRequest;
import com.backend.meal.planner.dto.response.MealPlanResponse;
import com.backend.meal.planner.exception.InvalidDateRangeException;
import com.backend.meal.planner.exception.MealPlanNotFoundException;
import com.backend.meal.planner.exception.RecipeNotFoundException;
import com.backend.meal.planner.model.MealPlan;
import com.backend.meal.planner.model.Recipe;
import com.backend.meal.planner.repository.MealPlanRepository;
import com.backend.meal.planner.repository.RecipeRepository;
import com.backend.meal.planner.service.interfaces.IMealPlanService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MealPlanServiceImpl implements IMealPlanService {

    private final MealPlanRepository mealPlanRepository;
    private final RecipeRepository recipeRepository;

    // CREATE
    @Override
    public MealPlanResponse create(MealPlanRequest request) {

        Recipe recipe = recipeRepository.findById(request.recipeId())
                .orElseThrow(() ->
                        new RecipeNotFoundException(
                                "Recipe not found with ID: " + request.recipeId()
                        ));;

        MealPlan mealPlan = new MealPlan(
                request.date(),
                recipe,
                request.mealType()
        );

        MealPlan savedMealPlan = mealPlanRepository.save(mealPlan);

        return mapToResponse(savedMealPlan);
    }

    // GET ALL
    @Override
    @Transactional(readOnly = true)
    public List<MealPlanResponse> findAll(Pageable pageable) {

        return mealPlanRepository.findAll(pageable)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY ID
    @Override
    @Transactional(readOnly = true)
    public MealPlanResponse findById(Long id) {

        MealPlan mealPlan = findMealPlan(id);

        return mapToResponse(mealPlan);
    }

    // UPDATE
    @Override
    public MealPlanResponse update(
            Long id,
            MealPlanRequest request) {

        MealPlan mealPlan = findMealPlan(id);

        Recipe recipe = recipeRepository.findById(request.recipeId())
                .orElseThrow(() ->
                        new RecipeNotFoundException(
                                "Recipe not found with ID: " + request.recipeId()
                        ));

        mealPlan.setDate(request.date());
        mealPlan.setRecipe(recipe);
        mealPlan.setMealType(request.mealType());

        MealPlan updatedMealPlan =
                mealPlanRepository.save(mealPlan);

        return mapToResponse(updatedMealPlan);
    }

    // DELETE
    @Override
    public void delete(Long id) {

        MealPlan mealPlan = findMealPlan(id);

        mealPlanRepository.delete(mealPlan);
    }

    // GET BY DATE
    @Override
    @Transactional(readOnly = true)
    public List<MealPlanResponse> findByDate(LocalDate date) {

        return mealPlanRepository.findByDate(date)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<MealPlanResponse> findByDateBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException("Start date cannot be after end date");
        }
        return mealPlanRepository.findByDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // HELPER METHODS

    private MealPlan findMealPlan(Long id) {

        return mealPlanRepository.findById(id)
                .orElseThrow(() ->
                        new MealPlanNotFoundException(
                                "Meal plan not found with ID: " + id
                        ));
    }

    private MealPlanResponse mapToResponse(MealPlan mealPlan) {

        return new MealPlanResponse(
                mealPlan.getId(),
                mealPlan.getDate(),
                mealPlan.getRecipe().getRecipeId(),
                mealPlan.getRecipe().getName(),
                mealPlan.getMealType()
        );
    }
}