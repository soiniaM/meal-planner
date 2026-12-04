package com.backend.meal.planner.service.interfaces;

import com.backend.meal.planner.dto.response.ShoppingListItemResponse;

import java.time.LocalDate;
import java.util.List;

public interface IShoppingListService {

    List<ShoppingListItemResponse> generateShoppingList(
            LocalDate startDate,
            LocalDate endDate
    );
}