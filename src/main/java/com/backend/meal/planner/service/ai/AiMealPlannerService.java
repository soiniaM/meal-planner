package com.backend.meal.planner.service.ai;

import com.backend.meal.planner.dto.ChatStatus;
import com.backend.meal.planner.dto.DailyMealPlan;
import com.backend.meal.planner.dto.MessageRole;
import com.backend.meal.planner.dto.ai.MealPlanRequirements;
import com.backend.meal.planner.dto.ai.RecipeCandidate;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatRequest;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanChatResponse;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanRequirement;
import com.backend.meal.planner.dto.ai.mealplan.MealPlanResponse;
import com.backend.meal.planner.model.Recipe;
import com.backend.meal.planner.model.ai.ChatMessage;
import com.backend.meal.planner.model.ai.Conversation;
import com.backend.meal.planner.model.ai.PlannedMeal;
import com.backend.meal.planner.repository.RecipeRepository;
import com.backend.meal.planner.service.interfaces.IRecipeService;
import com.backend.meal.planner.utils.Tools;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.backend.meal.planner.utils.Tools.REQUIREMENTS_SYSTEM_PROMPT;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiMealPlannerService implements IAIMealPlanService {

    // Constructor injection for the ChatClient, ObjectMapper, and Validator
    private final ConversationService conversationService;
    private final ChatMessageService chatMessageService;
    private final MealPlanRequirementService requirementService;
    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final RecipeRepository recipeRepository;
    private final IRecipeService recipeService;
    private final ChatClient chatClient;


    @Override
    @Transactional
    public MealPlanChatResponse generate(MealPlanChatRequest request) {

        //  Create or retrieve conversation history
        Conversation conversation =
                conversationService.getOrCreate(request.conversationId());

        UUID conversationId = conversation.getId();

        //  Retrieve previous conversation history
        List<ChatMessage> history =
                chatMessageService.getHistory(conversationId);

        // Retrieve previously saved requirements
        MealPlanRequirements previousRequirements =
                requirementService.findByConversation(conversation.getId())
                        .map(this::toRequirementsDto)
                        .orElse(null);

        //  Save current user message
        chatMessageService.saveMessage(
                conversation,
                MessageRole.USER,
                request.message()
        );

        // Extract updated requirements using AI
        MealPlanRequirements requirements =
                extractRequirements(
                        request.message(),
                        history,
                        previousRequirements
                );

        //  Validate extracted requirements
        Set<ConstraintViolation<MealPlanRequirements>> violations =
                validator.validate(requirements);

        if (!violations.isEmpty()) {
            String assistantMessage =
                    "I need a little more information before generating "
                            + "your meal plan. Please provide the missing or "
                            + "correct the invalid requirements.";

            chatMessageService.saveMessage(
                    conversation,
                    MessageRole.ASSISTANT,
                    assistantMessage
            );

            //  Return response
            return new MealPlanChatResponse(
                    conversation.getId().toString(),
                    ChatStatus.PLAN_GENERATED,
                    assistantMessage,
                    requirements,
                    null
            );

        }

        // Persist updated requirements
        requirementService.save(
                conversation,
                requirements
        );

        // Generate meal plan
        MealPlanResponse mealPlan =
                aiGenerateMealPlan(
                        request.message(),
                        requirements
                );
        //  Save assistant response
        String assistantMessage =
                "Your meal plan has been generated successfully.";

        chatMessageService.saveMessage(
                conversation,
                MessageRole.ASSISTANT,
                assistantMessage);

        // Return response
        return new MealPlanChatResponse(
                conversationId.toString(),
                ChatStatus.PLAN_GENERATED,
                assistantMessage,
                requirements,
                mealPlan
        );
    }

    private MealPlanResponse aiGenerateMealPlan(String userMessage,
                                                MealPlanRequirements requirements) {


        try {

            // Check whether database recipes are required.
            boolean databaseOnly =
                    Boolean.TRUE.equals(requirements.databaseRecipesOnly());

            // 2. Retrieve database recipes only when required.
            List<RecipeCandidate> availableRecipes =
                    databaseOnly
                            ? recipeService.getAvailableRecipeCandidates()
                            : List.of();

            if (databaseOnly && availableRecipes.isEmpty()) {
                throw new IllegalStateException(
                        "No recipes are available in the database."
                );
            }

            String userPrompt = """
                    Generate a meal plan based on the following information.
                     ORIGINAL USER REQUEST:
                                    %s
                      EXTRACTED REQUIREMENTS:
                      %s
                    """.formatted(userMessage,
                    objectMapper.writeValueAsString(requirements)
            );

            MealPlanResponse response = chatClient
                    .prompt()
                    .system(Tools.MEAL_GENERATION_PROMPT)
                    .user(userPrompt)
                    .call()
                    .entity(MealPlanResponse.class);

            // Validate the generated response structure.
            validateMealPlanStructure(response);

            if (databaseOnly) {
                Map<String, Recipe> validRecipes =
                       validateDatabaseRecipes(
                                response,
                                availableRecipes
                        );

                // Remove meals whose recipes are not in the database.
                response = filterMealPlanToDatabaseRecipes(
                        response,
                        validRecipes
                );
            }
                validateMealPlanResponse(response, requirements);

            return response;

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to serialize meal plan requirements", e);
        }
    }

    private MealPlanRequirements extractRequirements(String currentMessage, List<ChatMessage> history,
                                                    MealPlanRequirements previousRequirements) {

        List<Message> messages = new ArrayList<>();

        //  Add previous requirements
        String systemPrompt = REQUIREMENTS_SYSTEM_PROMPT
                + """
                
                Previously saved structured requirements:
                %s
                
                Treat these saved requirements as the current baseline.
                Preserve them unless the user explicitly changes them.
                """.formatted(
                previousRequirements == null
                        ? "No previous requirements."
                        : previousRequirements
        );

        messages.add(new SystemMessage(systemPrompt));

        // 2. Previous conversation
        for (ChatMessage chatMessage : history) {

            if (chatMessage.getRole() == MessageRole.USER) {
                messages.add(
                        new UserMessage(chatMessage.getContent())
                );
            } else {
                messages.add(
                        new AssistantMessage(chatMessage.getContent())
                );
            }
        }

        //  Add the user current message
        messages.add(new UserMessage(currentMessage));

        //  Ask AI to extract structured requirements
        return chatClient
                .prompt()
                .messages(messages)
                .call()
                .entity(MealPlanRequirements.class);
    }

    private void validateMealPlanStructure(MealPlanResponse response) {

        if (response == null
                || response.days() == null
                || response.days().isEmpty()) {

            throw new IllegalStateException(
                    "The AI generated an empty meal plan."
            );
        }

        for (DailyMealPlan day : response.days()) {

            if (day == null || day.meals() == null) {
                throw new IllegalStateException(
                        "The generated meal plan contains an invalid day."
                );
            }
        }
    }

    private MealPlanResponse filterMealPlanToDatabaseRecipes(
            MealPlanResponse generatedPlan,
            Map<String, Recipe> validRecipes) {

        List<DailyMealPlan> filteredDays =
                generatedPlan.days().stream()
                        .map(day -> {

                            List<PlannedMeal> validMeals =
                                    day.meals().stream()
                                            .filter(Objects::nonNull)
                                            .filter(meal ->
                                                    validRecipes.containsKey(
                                                            meal.recipeName()
                                                    )
                                            )
                                            .toList();

                            return new DailyMealPlan(
                                    day.date(),
                                    validMeals
                            );
                        })
                        .toList();

        return new MealPlanResponse(filteredDays);
    }


    private void validateMealPlanResponse(
            MealPlanResponse response,
            MealPlanRequirements requirements) {

        Set<ConstraintViolation<MealPlanResponse>> violations =
                validator.validate(response);

        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));

            throw new IllegalStateException(
                    "Invalid generated meal plan: " + errors
            );
        }

        if (response.days().size() != requirements.numberOfDays()) {
            throw new IllegalStateException(
                    "Generated meal plan has an incorrect number of days."
            );
        }

        for (DailyMealPlan day : response.days()) {
            if (day.meals().size() != requirements.mealsPerDay()) {
                throw new IllegalStateException(
                        "Incorrect number of meals for " + day.date()
                );
            }
        }


    }

    private Map<String, Recipe> validateDatabaseRecipes(
            MealPlanResponse generatedPlan,
            List<RecipeCandidate> availableRecipes) {

        // 1. Build the database allowlist.
        Map<String, RecipeCandidate> allowedRecipes =
                availableRecipes.stream()
                        .collect(Collectors.toMap(
                                RecipeCandidate::name,
                                Function.identity(),
                                (existing, replacement) -> existing
                        ));

        // Extract AI-generated recipe names.
        List<String> generatedNames =
                generatedPlan.days().stream()
                        .filter(Objects::nonNull)
                        .filter(day -> day.meals() != null)
                        .flatMap(day -> day.meals().stream())
                        .filter(Objects::nonNull)
                        .map(PlannedMeal::recipeName)
                        .toList();


        // Keep only valid, unique names.
        Set<String> validNames = generatedNames.stream()
                .filter(name -> name != null && !name.isBlank())
                .filter(name -> {
                    if (!allowedRecipes.containsKey(name)) {
                        log.warn("Ignoring unknown AI recipe: {}", name);
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (validNames.isEmpty()) {
            throw new IllegalArgumentException(
                    "No valid database recipes were generated."
            );
        }

        // Retrieve actual database entities.
        List<Recipe> existingRecipes =
                recipeRepository.findAllByNameIn(validNames);

        Map<String, Recipe> existingByName =
                existingRecipes.stream()
                        .collect(Collectors.toMap(
                                Recipe::getName,
                                Function.identity()
                        ));


        // 5. Verify database identity.
        for (Map.Entry<String, Recipe> entry : existingByName.entrySet()) {

            RecipeCandidate candidate = allowedRecipes.get(entry.getKey());
            Recipe actualRecipe = entry.getValue();

            if (!Objects.equals(
                    candidate.recipeId(),
                    actualRecipe.getRecipeId())) {

                throw new IllegalStateException(
                        "Recipe identity mismatch: " + entry.getKey()
                );
            }
        }
        return existingByName;
    }

    private MealPlanRequirements toRequirementsDto(
            MealPlanRequirement entity) {

        if (entity == null) {
            return null;
        }

        return new MealPlanRequirements(
                entity.getNumberOfDays(),
                entity.getHealthy(),
                entity.getLowCarb(),
                entity.getDietaryPreference(),
                entity.getHighProtein(),
                entity.getDatabaseRecipesOnly(),
                entity.getMealsPerDay(),
                entity.getExcludedIngredients(),
                entity.getAdditionalPreferences()
        );
    }

}