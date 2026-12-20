package pl.edu.pw.mealplanner.ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnitRepository extends JpaRepository<Unit, Long> {
    List<Unit> findAllByOrderByNameAsc();
}