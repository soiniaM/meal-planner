package com.backend.meal.planner.service.interfaces;

import com.backend.meal.planner.dto.ai.RecipeCandidate;
import com.backend.meal.planner.dto.request.RecipeRequest;
import com.backend.meal.planner.dto.response.RecipeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IRecipeService {

    RecipeResponse createRecipe(RecipeRequest request);

    Page<RecipeResponse> getAllRecipes(Pageable pageable);

    RecipeResponse getRecipeById(Long recipeId);

    RecipeResponse updateRecipe(
            Long recipeId,
            RecipeRequest request
    );

    void deleteRecipe(Long recipeId);

    List<RecipeCandidate> findMatchingRecipes(String keyword);

    List<RecipeCandidate> getAvailableRecipeCandidates();

}