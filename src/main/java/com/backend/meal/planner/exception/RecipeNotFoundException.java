package com.backend.meal.planner.exception;

public class RecipeNotFoundException
        extends RuntimeException {

    public RecipeNotFoundException(String message) {
        super(message);
    }
}