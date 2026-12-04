package com.backend.meal.planner.service.implementations;

import com.backend.meal.planner.dto.ai.RecipeCandidate;
import com.backend.meal.planner.dto.request.IngredientRequest;
import com.backend.meal.planner.dto.request.RecipeRequest;
import com.backend.meal.planner.dto.response.RecipeResponse;
import com.backend.meal.planner.exception.RecipeNotFoundException;
import com.backend.meal.planner.mapper.RecipeMapper;
import com.backend.meal.planner.model.Ingredient;
import com.backend.meal.planner.model.Recipe;
import com.backend.meal.planner.repository.IngredientRepository;
import com.backend.meal.planner.repository.RecipeRepository;
import com.backend.meal.planner.service.interfaces.IRecipeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RecipeServiceImpl implements IRecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;

    @Override
    @Transactional
    public RecipeResponse createRecipe(RecipeRequest request) {

        Recipe recipe = recipeMapper.toEntity(request);

        Recipe savedRecipe = recipeRepository.save(recipe);

        return recipeMapper.toResponse(savedRecipe);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RecipeResponse> getAllRecipes(Pageable pageable) {

        return recipeRepository.findAll(pageable)
                .map(recipeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeResponse getRecipeById(Long recipeId) {

        Recipe recipe = findRecipeOrThrow(recipeId);

        return recipeMapper.toResponse(recipe);
    }

    @Override
    public RecipeResponse updateRecipe(
            Long recipeId,
            RecipeRequest request) {

        Recipe recipe = findRecipeOrThrow(recipeId);

        recipeMapper.updateEntity(recipe, request);

        Recipe updatedRecipe = recipeRepository.save(recipe);

        return recipeMapper.toResponse(updatedRecipe);
    }

    @Override
    public void deleteRecipe(Long recipeId) {

        Recipe recipe = findRecipeOrThrow(recipeId);

        recipeRepository.delete(recipe);
    }

    @Override
    public List<RecipeCandidate> getAvailableRecipeCandidates() {

        return recipeRepository.findAll()
                .stream()
                .map(recipe -> new RecipeCandidate(
                        recipe.getRecipeId(),
                        recipe.getName()
                ))
                .toList();
    }

    @Override
    public List<RecipeCandidate> findMatchingRecipes(String keyword) {

        List<Recipe> recipes;

        if (keyword == null || keyword.isBlank()) {
            recipes = recipeRepository.findAll();
        } else {
            recipes = recipeRepository
                    .findByNameContainingIgnoreCase(keyword);
        }

        return recipes.stream()
                .map(this::toCandidate)
                .toList();
    }

    private Ingredient getOrCreateIngredient(IngredientRequest request) {

        return ingredientRepository
                .findByNameIgnoreCaseAndUnit(
                        request.name(),
                        request.unit()
                )
                .orElseGet(() -> {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setName(request.name());
                    ingredient.setUnit(request.unit());

                    return ingredientRepository.save(ingredient);
                });
    }

    private RecipeCandidate toCandidate(Recipe recipe) {

        return new RecipeCandidate(
                recipe.getRecipeId(),
                recipe.getName()
        );
    }

    private Recipe findRecipeOrThrow(Long recipeId) {

        return recipeRepository.findById(recipeId)
                .orElseThrow(() ->
                        new RecipeNotFoundException(
                                "Recipe not found with ID: " + recipeId
                        )
                );
    }
}