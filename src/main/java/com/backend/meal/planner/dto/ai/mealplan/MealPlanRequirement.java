package com.backend.meal.planner.dto.ai.mealplan;

import com.backend.meal.planner.model.ai.Conversation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meal_plan_requirements")
@Getter
@Setter
@NoArgsConstructor
public class MealPlanRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "conversation_id",
        nullable = false,
        unique = true
    )
    private Conversation conversation;

    private Integer numberOfDays;

    private Boolean healthy;

    private Boolean lowCarb;

    private String dietaryPreference;

    private Boolean highProtein;

    private Boolean databaseRecipesOnly;

    private Integer mealsPerDay;

    @ElementCollection
    private List<String> excludedIngredients = new ArrayList<>();

    @ElementCollection
    private List<String> additionalPreferences = new ArrayList<>();
}