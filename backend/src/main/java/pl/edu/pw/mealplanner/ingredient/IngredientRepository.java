package pl.edu.pw.mealplanner.ingredient;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    // Wszystkie składniki danego użytkownika, alfabetycznie
    List<Ingredient> findAllByUserIdOrderByNameAsc(Long userId);

    // Składnik tylko wtedy, gdy należy do tego użytkownika
    Optional<Ingredient> findByIdAndUserId(Long id, Long userId);

    // Sprawdzenie duplikatu nazwy przy dodawaniu
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);

    // Sprawdzenie duplikatu nazwy przy edycji
    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(Long userId, String name, Long id);

    // jak składnik jest użyty w przepisie nie można go usunąć
    @Query(value = "SELECT COUNT(*) FROM recipe_ingredients WHERE ingredient_id = :id", nativeQuery = true)
    long countUsagesInRecipes(@Param("id") Long id);
}