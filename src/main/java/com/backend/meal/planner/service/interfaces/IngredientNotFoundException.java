package com.backend.meal.planner.service.interfaces;

public class IngredientNotFoundException
        extends RuntimeException {

    public IngredientNotFoundException(String message) {
        super(message);
    }
}