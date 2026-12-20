package pl.edu.pw.mealplanner.planner.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyPlanResponse(
                LocalDate startDate,
                LocalDate endDate,
                List<MealTypeResponse> mealTypes,
                List<MealPlanEntryResponse> entries) {
}