package pl.edu.pw.mealplanner.planner.dto;

import pl.edu.pw.mealplanner.planner.MealType;

public record MealTypeResponse(
        Long id,
        String name,
        Integer displayOrder) {
    public static MealTypeResponse from(MealType mealType) {
        return new MealTypeResponse(
                mealType.getId(),
                mealType.getName(),
                mealType.getDisplayOrder());
    }
}