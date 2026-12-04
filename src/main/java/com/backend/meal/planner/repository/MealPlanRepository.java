package com.backend.meal.planner.repository;

import com.backend.meal.planner.model.MealType;
import com.backend.meal.planner.model.MealPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface MealPlanRepository
        extends JpaRepository<MealPlan, Long> {

    List<MealPlan> findByDate(LocalDate date);

    List<MealPlan> findByDateBetween(
        LocalDate startDate,
        LocalDate endDate
    );

    boolean existsByDateAndMealType(
        LocalDate date,
        MealType mealType
    );

    Page<MealPlan> findAll(Pageable pageable);

    List<MealPlan> findByDateBetweenOrderByDateAscMealTypeAsc(
            LocalDate startDate,
            LocalDate endDate
    );
}