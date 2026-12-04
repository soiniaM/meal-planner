package com.backend.meal.planner.service.interfaces;

import com.backend.meal.planner.dto.request.MealPlanRequest;
import com.backend.meal.planner.dto.response.MealPlanResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IMealPlanService {

    MealPlanResponse create(MealPlanRequest request);

    List<MealPlanResponse> findAll(Pageable pageable);

    MealPlanResponse findById(Long id);

    MealPlanResponse update(Long id, MealPlanRequest request);

    void delete(Long id);

    List<MealPlanResponse> findByDate(LocalDate date);

    List<MealPlanResponse> findByDateBetween(LocalDate startDate, LocalDate endDate);

}