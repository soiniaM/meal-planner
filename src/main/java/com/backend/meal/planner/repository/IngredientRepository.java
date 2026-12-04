package com.backend.meal.planner.repository;

import com.backend.meal.planner.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IngredientRepository
        extends JpaRepository<Ingredient, Long> {

        Optional<Ingredient> findByNameIgnoreCaseAndUnit(
                String name,
                String unit
        );

}