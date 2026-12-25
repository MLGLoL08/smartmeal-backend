package at.smartmeal.backend.repository;

import at.smartmeal.backend.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    boolean existsByIngredients_Ingredient_Id(Long ingredientId);
    boolean existsByTitleIgnoreCase(String title);
    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
    List<Recipe> findByTitleContainingIgnoreCase(String query);
}
