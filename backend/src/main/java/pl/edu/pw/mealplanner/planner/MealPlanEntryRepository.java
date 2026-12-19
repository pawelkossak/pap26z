package pl.edu.pw.mealplanner.planner;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MealPlanEntryRepository
        extends JpaRepository<MealPlanEntry, Long> {

    @Query("""
            SELECT e
            FROM MealPlanEntry e
            JOIN FETCH e.mealType
            WHERE e.user.id = :userId
              AND e.planDate BETWEEN :startDate AND :endDate
            ORDER BY e.planDate ASC, e.mealType.displayOrder ASC, e.id ASC
            """)
    List<MealPlanEntry> findMealsInDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    interface RecipeNameView {
        Long getId();

        String getName();
    }

    @Query(value = """
            SELECT r.id AS "id", r.name AS "name"
            FROM recipes r
            WHERE r.user_id = :userId
              AND r.id IN (:recipeIds)
            """, nativeQuery = true)
    List<RecipeNameView> findRecipeNames(
            @Param("userId") Long userId,
            @Param("recipeIds") List<Long> recipeIds);
}