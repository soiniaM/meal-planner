package com.backend.meal.planner.repository;

import com.backend.meal.planner.model.GroceryExpense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GroceryExpenseRepository
        extends JpaRepository<GroceryExpense, Long> {

    Page<GroceryExpense> findByPurchaseDateBetween(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    List<GroceryExpense> findByPurchaseDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}
