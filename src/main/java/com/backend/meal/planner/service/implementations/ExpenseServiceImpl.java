package com.backend.meal.planner.service.implementations;

import com.backend.meal.planner.dto.request.GroceryExpenseRequest;
import com.backend.meal.planner.dto.response.ExpenditureHistoryResponse;
import com.backend.meal.planner.dto.response.GroceryExpenseResponse;
import com.backend.meal.planner.dto.response.WeeklyExpenseResponse;
import com.backend.meal.planner.exception.InvalidDateRangeException;
import com.backend.meal.planner.model.GroceryExpense;
import com.backend.meal.planner.model.Ingredient;
import com.backend.meal.planner.repository.GroceryExpenseRepository;
import com.backend.meal.planner.repository.IngredientRepository;
import com.backend.meal.planner.service.interfaces.IExpenseService;
import com.backend.meal.planner.service.interfaces.IngredientNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements IExpenseService {

    private final GroceryExpenseRepository expenseRepository;
    private final IngredientRepository ingredientRepository;

    @Override
    @Transactional
    public List<GroceryExpenseResponse> recordExpenses(
            List<GroceryExpenseRequest> requests) {

        // 1. Extract distinct ingredient IDs
        Set<Long> ingredientIds = requests.stream()
                .map(GroceryExpenseRequest::ingredientId)
                .collect(Collectors.toSet());


        // 2. Retrieve all ingredients in one operation
        Map<Long, Ingredient> ingredientsById =
                ingredientRepository.findAllById(ingredientIds)
                        .stream()
                        .collect(Collectors.toMap(
                                Ingredient::getIngredientId,
                                Function.identity()
                        ));

        // 3. Validate that every ingredient exists
        Set<Long> missingIngredientIds = new HashSet<>(ingredientIds);
        missingIngredientIds.removeAll(ingredientsById.keySet());

        if (!missingIngredientIds.isEmpty()) {
            throw new IngredientNotFoundException(
                    "Ingredients not found with IDs: "
                            + missingIngredientIds
            );
        }

        // 4. Convert requests into entities
        List<GroceryExpense> expenses = requests.stream()
                .map(request -> toEntity(
                        request,
                        ingredientsById.get(request.ingredientId())
                ))
                .toList();

        return expenseRepository.saveAll(expenses)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ExpenditureHistoryResponse getExpenditureHistory(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        // 1. Resolve the date range
        if (startDate == null && endDate == null) {
            YearMonth currentMonth = YearMonth.now();

            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();

        } else if (startDate == null || endDate == null) {
            throw new InvalidDateRangeException(
                    "Both startDate and endDate must be provided."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException(
                    "Start date cannot be after end date."
            );
        }

        // 2. Retrieve paginated expenses within the date range
        Page<GroceryExpense> expensePage =
                expenseRepository.findByPurchaseDateBetween(
                        startDate, endDate, pageable
                );

        // 3. Retrieve all expenses within the same date range
        List<GroceryExpense> expenses =
                expenseRepository.findByPurchaseDateBetween(
                        startDate, endDate
                );

        // 4. Calculate weekly expenditure
        Map<LocalDate, BigDecimal> weeklyExpenses =
                calculateWeeklyExpenses(expenses);

        // 5. Calculate average weekly expenditure
        BigDecimal average =
                calculateAverageWeeklyExpense(weeklyExpenses);

        // 6. Map paginated expenses
        Page<GroceryExpenseResponse> expenseResponses =
                expensePage.map(this::toResponse);

        // 7. Map weekly statistics
        List<WeeklyExpenseResponse> weeklyResponses =
                weeklyExpenses.entrySet()
                        .stream()
                        .map(entry -> new WeeklyExpenseResponse(
                                entry.getKey(),
                                entry.getValue()
                        ))
                        .toList();

        return new ExpenditureHistoryResponse(
                expenseResponses,
                weeklyResponses,
                average
        );
    }

    private Map<LocalDate, BigDecimal> calculateWeeklyExpenses(List<GroceryExpense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getPurchaseDate()
                                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                        TreeMap::new,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                GroceryExpense::getTotalPrice,
                                BigDecimal::add
                        )

                ));
    }


    private BigDecimal calculateAverageWeeklyExpense(Map<LocalDate, BigDecimal> weeklyExpenses) {

        if (weeklyExpenses.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = weeklyExpenses.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(weeklyExpenses.size()),
                2,
                RoundingMode.HALF_UP
        );
    }
    private GroceryExpense toEntity(
            GroceryExpenseRequest request,
            Ingredient ingredient) {

        GroceryExpense expense = new GroceryExpense();

        expense.setIngredient(ingredient);
        expense.setQuantity(request.quantity());
        expense.setUnit(request.unit());
        expense.setTotalPrice(request.price());
        expense.setPurchaseDate(request.purchaseDate());

        return expense;
    }

    private GroceryExpenseResponse toResponse(GroceryExpense expense) {

        return new GroceryExpenseResponse(
                expense.getExpenseId(),
                expense.getIngredient().getIngredientId(),
                expense.getIngredient().getName(),
                expense.getQuantity(),
                expense.getUnit(),
                expense.getTotalPrice(),
                expense.getPurchaseDate()
        );
    }
}
