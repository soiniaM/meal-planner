package com.backend.meal.planner.controller;

import com.backend.meal.planner.dto.request.RecipeRequest;
import com.backend.meal.planner.dto.response.RecipeResponse;
import com.backend.meal.planner.service.interfaces.IRecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final IRecipeService recipeService;

    // CREATE
    @PostMapping
    public ResponseEntity<RecipeResponse> createRecipe(
            @Valid @RequestBody RecipeRequest request) {

        RecipeResponse response =
                recipeService.createRecipe(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // READ ALL
    @GetMapping
    public Page<RecipeResponse> getAllRecipes(@ParameterObject @PageableDefault(
            page = 0,
            size = 10,
            sort = "name",
            direction = Sort.Direction.ASC
    ) Pageable pageable) {

        return recipeService.getAllRecipes(pageable);
    }

    // READ ONE
    @GetMapping("/{recipeId}")
    public RecipeResponse getRecipeById(
            @PathVariable Long recipeId) {

        return recipeService.getRecipeById(recipeId);
    }

    // UPDATE
    @PutMapping("/{recipeId}")
    public RecipeResponse updateRecipe(
            @PathVariable Long recipeId,
            @Valid @RequestBody RecipeRequest request) {
        return recipeService.updateRecipe(recipeId, request);
    }

    // DELETE
    @DeleteMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(@PathVariable Long recipeId) {

        recipeService.deleteRecipe(recipeId);
    }
}