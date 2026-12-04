package com.backend.meal.planner.service.interfaces;

import com.backend.meal.planner.dto.request.GroceryExpenseRequest;
import com.backend.meal.planner.dto.response.ExpenditureHistoryResponse;
import com.backend.meal.planner.dto.response.GroceryExpenseResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IExpenseService {

    List<GroceryExpenseResponse> recordExpenses(
            List<GroceryExpenseRequest> requests
    );

    ExpenditureHistoryResponse getExpenditureHistory(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );
}
