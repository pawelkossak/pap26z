package pl.edu.pw.mealplanner.planner.dto;

import pl.edu.pw.mealplanner.planner.MealPlanEntry;

import java.time.LocalDate;

public record MealPlanEntryResponse(
        Long id,
        Long recipeId,
        String recipeName,
        Long mealTypeId,
        LocalDate planDate,
        Integer portions) {
    public static MealPlanEntryResponse from(
            MealPlanEntry entry, String recipeName) {

        return new MealPlanEntryResponse(
                entry.getId(),
                entry.getRecipeId(),
                recipeName,
                entry.getMealType().getId(),
                entry.getPlanDate(),
                entry.getPortions());
    }
}