package com.backend.meal.planner.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "meal_plans", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"date", "recipe_id", "mealType"})
})
@Getter
@Setter
@NoArgsConstructor
public class MealPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "meal_date")
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    public MealPlan(LocalDate date, Recipe recipe, MealType mealType) {
        this.date = date;
        this.recipe = recipe;
        this.mealType = mealType;
    }
}