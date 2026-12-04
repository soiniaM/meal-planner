
package com.backend.meal.planner.controller;

import com.backend.meal.planner.dto.request.MealPlanRequest;
import com.backend.meal.planner.dto.response.MealPlanResponse;
import com.backend.meal.planner.service.interfaces.IMealPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meal-plans")
@RequiredArgsConstructor
public class MealPlanController {

    private final IMealPlanService mealPlanService;

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MealPlanResponse create(
            @Valid @RequestBody MealPlanRequest request) {

        return mealPlanService.create(request);
    }

    // GET ALL
    @GetMapping
    public List<MealPlanResponse> findAll(@PageableDefault(
            page = 0,
            size = 10,
            sort = "date",
            direction = Sort.Direction.DESC
    )Pageable pageable) {

        return mealPlanService.findAll(pageable);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public MealPlanResponse findById(
            @PathVariable Long id) {

        return mealPlanService.findById(id);
    }

    // GET BY DATE
    @GetMapping("/date/{date}")
    public List<MealPlanResponse> findByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return mealPlanService.findByDate(date);
    }

    // GET MEAL PLANS BETWEEN TWO DATES
    @GetMapping("/date-range")
    public List<MealPlanResponse> findByDateBetween(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return mealPlanService.findByDateBetween(startDate, endDate);
    }
    // UPDATE
    @PutMapping("/{id}")
    public MealPlanResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MealPlanRequest request) {

        return mealPlanService.update(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {

        mealPlanService.delete(id);
    }
}
