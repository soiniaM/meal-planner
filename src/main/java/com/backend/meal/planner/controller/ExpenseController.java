package com.backend.meal.planner.controller;

import com.backend.meal.planner.dto.request.GroceryExpenseRequest;
import com.backend.meal.planner.dto.response.ExpenditureHistoryResponse;
import com.backend.meal.planner.dto.response.GroceryExpenseResponse;
import com.backend.meal.planner.service.interfaces.IExpenseService;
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
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final IExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<GroceryExpenseResponse> recordExpenses(
            @Valid @RequestBody List<GroceryExpenseRequest> requests) {

        return expenseService.recordExpenses(requests);
    }

    @GetMapping("/history")
    public ExpenditureHistoryResponse getExpenditureHistory(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "purchaseDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        ExpenditureHistoryResponse response =
                expenseService.getExpenditureHistory(
                        startDate,
                        endDate,
                        pageable
                );

        return response;
    }
}