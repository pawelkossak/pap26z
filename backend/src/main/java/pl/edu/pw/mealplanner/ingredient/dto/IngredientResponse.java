package pl.edu.pw.mealplanner.ingredient.dto;
import pl.edu.pw.mealplanner.ingredient.Ingredient;

// Dane wysyłane do frontendu (bez obiektu User, żeby nie wysyłać hasła itp.)
public record IngredientResponse(
        Long id,
        String name,
        Long unitId,
        String unitAbbreviation,
        Long categoryId,
        String categoryName
) {
    public static IngredientResponse from(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit().getId(),
                ingredient.getUnit().getAbbreviation(),
                ingredient.getCategory() != null ? ingredient.getCategory().getId() : null,
                ingredient.getCategory() != null ? ingredient.getCategory().getName() : null
        );
    }
}