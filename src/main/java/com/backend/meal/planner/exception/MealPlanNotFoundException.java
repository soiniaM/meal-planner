package com.backend.meal.planner.exception;

public class MealPlanNotFoundException extends RuntimeException {

    public MealPlanNotFoundException(String message) {
        super(message);
    }
}