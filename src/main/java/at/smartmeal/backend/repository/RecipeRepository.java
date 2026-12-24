package at.smartmeal.backend.repository;

import at.smartmeal.backend.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    boolean existsByIngredients_Ingredient_Id(Long ingredientId);
}
