package pl.edu.pw.mealplanner.ingredient;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.pw.mealplanner.ingredient.dto.CategoryResponse;
import pl.edu.pw.mealplanner.ingredient.dto.IngredientRequest;
import pl.edu.pw.mealplanner.ingredient.dto.IngredientResponse;
import pl.edu.pw.mealplanner.ingredient.dto.UnitResponse;
import pl.edu.pw.mealplanner.user.User;
import pl.edu.pw.mealplanner.user.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final UnitRepository unitRepository;
    private final IngredientCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // słowniki do list rozwijanych (units, category, ingredients)

    @Transactional(readOnly = true)
    public List<UnitResponse> getUnits() {
        return unitRepository.findAllByOrderByNameAsc().stream()
                .map(UnitResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    // składniki

    @Transactional(readOnly = true)
    public List<IngredientResponse> getMyIngredients() {
        User user = currentUser();
        return ingredientRepository.findAllByUserIdOrderByNameAsc(user.getId()).stream()
                .map(IngredientResponse::from)
                .toList();
    }

    @Transactional
    public IngredientResponse create(IngredientRequest request) {
        User user = currentUser();
        String name = request.name().trim();

        if (ingredientRepository.existsByUserIdAndNameIgnoreCase(user.getId(), name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Masz już składnik o nazwie: " + name);
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setUser(user);
        fillFromRequest(ingredient, request, name);

        return IngredientResponse.from(ingredientRepository.save(ingredient));
    }

    @Transactional
    public IngredientResponse update(Long id, IngredientRequest request) {
        User user = currentUser();
        Ingredient ingredient = findOwned(id, user);
        String name = request.name().trim();

        if (ingredientRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(user.getId(), name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Masz już składnik o nazwie: " + name);
        }

        fillFromRequest(ingredient, request, name);
        return IngredientResponse.from(ingredientRepository.save(ingredient));
    }

    @Transactional
    public void delete(Long id) {
        User user = currentUser();
        Ingredient ingredient = findOwned(id, user);

        if (ingredientRepository.countUsagesInRecipes(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Nie można usunąć składnika, który jest używany w przepisach");
        }

        ingredientRepository.delete(ingredient);
    }

    // metody
    private void fillFromRequest(Ingredient ingredient, IngredientRequest request, String name) {
        ingredient.setName(name);
        Unit unit = unitRepository.findById(request.unitId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nieznana jednostka"));
        ingredient.setUnit(unit);

        if (request.categoryId() != null) {
            IngredientCategory category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nieznana kategoria"));
            ingredient.setCategory(category);
        } else {
            ingredient.setCategory(null);
        }
    }

    private Ingredient findOwned(Long id, User user) {
        // błąd dla cudzych składników
        return ingredientRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono składnika"));
    }

    // Zalogowany użytkownik
    // getName() zwraca maila
    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak zalogowanego użytkownika");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nieznany użytkownik"));
    }
}