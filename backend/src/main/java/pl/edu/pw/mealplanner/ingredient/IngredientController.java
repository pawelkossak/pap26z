package pl.edu.pw.mealplanner.ingredient;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.mealplanner.ingredient.dto.CategoryResponse;
import pl.edu.pw.mealplanner.ingredient.dto.IngredientRequest;
import pl.edu.pw.mealplanner.ingredient.dto.IngredientResponse;
import pl.edu.pw.mealplanner.ingredient.dto.UnitResponse;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    // Słowniki do formularza
    @GetMapping("/units")
    public List<UnitResponse> getUnits() {
        return ingredientService.getUnits();
    }

    @GetMapping("/ingredient-categories")
    public List<CategoryResponse> getCategories() {
        return ingredientService.getCategories();
    }

    // F04: składniki zalogowanego użytkownika
    @GetMapping("/ingredients")
    public List<IngredientResponse> getMyIngredients() {
        return ingredientService.getMyIngredients();
    }

    @PostMapping("/ingredients")
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientResponse create(@Valid @RequestBody IngredientRequest request) {
        return ingredientService.create(request);
    }

    @PutMapping("/ingredients/{id}")
    public IngredientResponse update(@PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        return ingredientService.update(id, request);
    }

    @DeleteMapping("/ingredients/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ingredientService.delete(id);
    }
}