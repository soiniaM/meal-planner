package com.backend.meal.planner.controller;

import com.backend.meal.planner.dto.response.ShoppingListItemResponse;
import com.backend.meal.planner.service.interfaces.IShoppingListService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shopping-list")
@RequiredArgsConstructor
public class ShoppingListController {

    private final IShoppingListService shoppingListService;

    @GetMapping
    public List<ShoppingListItemResponse> generateShoppingList(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return shoppingListService.generateShoppingList(
                startDate,
                endDate
        );
    }
}