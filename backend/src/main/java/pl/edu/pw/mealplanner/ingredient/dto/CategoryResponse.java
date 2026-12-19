package pl.edu.pw.mealplanner.ingredient.dto;
import pl.edu.pw.mealplanner.ingredient.IngredientCategory;

public record CategoryResponse(Long id, String name) {
    public static CategoryResponse from(IngredientCategory category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}