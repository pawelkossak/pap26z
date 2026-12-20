package pl.edu.pw.mealplanner.planner;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealTypeRepository extends JpaRepository<MealType, Long> {

    List<MealType> findAllByOrderByDisplayOrderAsc();
}