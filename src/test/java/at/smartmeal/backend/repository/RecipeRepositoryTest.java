package at.smartmeal.backend.repository;

import at.smartmeal.backend.entity.*;
import at.smartmeal.backend.enums.UnitType;
import at.smartmeal.backend.support.PostgresIntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static at.smartmeal.backend.support.TestData.ingredient;
import static org.junit.jupiter.api.Assertions.*;

@Transactional
class RecipeRepositoryTest extends PostgresIntegrationTest {
    @Autowired RecipeRepository repository;
    @Autowired IngredientRepository ingredientRepository;
    @Autowired EntityManager entityManager;

    @Test
    void titleSearchAndDuplicateCheck_shouldUseCaseInsensitiveMatching() {
        var recipe = new Recipe();
        recipe.setTitle("Repo-Test-Kartoffelsuppe");
        recipe.setServings(2);
        repository.saveAndFlush(recipe);
        assertTrue(repository.existsByTitleIgnoreCase("repo-test-kartoffelsuppe"));
        assertFalse(repository.existsByTitleIgnoreCaseAndIdNot("REPO-TEST-KARTOFFELSUPPE", recipe.getId()));
        assertTrue(repository.existsByTitleIgnoreCaseAndIdNot("repo-test-kartoffelsuppe", -1L));
        assertTrue(repository.findByTitleContainingIgnoreCase("TEST-KART").stream()
                .map(Recipe::getId).anyMatch(recipe.getId()::equals));
    }

    @Test
    void ingredientReference_shouldBeFoundAndRemovedWhenRecipeIsDeleted() {
        var ingredient = ingredientRepository.saveAndFlush(ingredient(null, "Repo-Test-Milch"));
        var recipe = new Recipe();
        recipe.setTitle("Repo-Test-Rezept");
        recipe.setServings(1);
        var link = new RecipeIngredient();
        link.setIngredient(ingredient);
        link.setAmount(BigDecimal.ONE);
        link.setUnit(UnitType.G);
        recipe.addIngredient(link);
        repository.saveAndFlush(recipe);
        entityManager.clear();

        assertTrue(repository.existsByIngredients_Ingredient_Id(ingredient.getId()));
        repository.deleteById(recipe.getId());
        repository.flush();
        assertFalse(repository.existsByIngredients_Ingredient_Id(ingredient.getId()));
        assertTrue(ingredientRepository.existsById(ingredient.getId()));
    }
}
