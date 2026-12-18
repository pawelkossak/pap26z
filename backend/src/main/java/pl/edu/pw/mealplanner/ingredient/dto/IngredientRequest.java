package pl.edu.pw.mealplanner.ingredient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Dane przychodzące z frontendu przy dodawaniu i edycji składnika
public record IngredientRequest(
        @NotBlank(message = "Nazwa jest wymagana")
        @Size(max = 100, message = "Nazwa może mieć maksymalnie 100 znaków")
        String name,

        @NotNull(message = "Jednostka jest wymagana")
        Long unitId,

        // opcjonalna
        Long categoryId
) {
}
