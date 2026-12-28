package at.smartmeal.backend.integration;

import at.smartmeal.backend.dto.request.*;
import at.smartmeal.backend.dto.response.RecipeResponse;
import at.smartmeal.backend.enums.UnitType;
import at.smartmeal.backend.exception.*;
import at.smartmeal.backend.repository.*;
import at.smartmeal.backend.service.*;
import at.smartmeal.backend.support.PostgresIntegrationTest;
import org.junit.jupiter.api.*;
import javax.sql.DataSource;
import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.util.List;
import static at.smartmeal.backend.support.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

// No @Transactional here: each service call commits independently.
class RecipeManagementIntegrationTest extends PostgresIntegrationTest {
    @Autowired IngredientService ingredientService;
    @Autowired RecipeService recipeService;
    @Autowired IngredientRepository ingredientRepository;
    @Autowired RecipeRepository recipeRepository;
    @Autowired DataSource dataSource;

    @BeforeEach
    void setUp() throws SQLException { cleanTestDatabase(); }

    @AfterEach
    void tearDown() throws SQLException { cleanTestDatabase(); }

    private void cleanTestDatabase() throws SQLException {
        // Defensive check before destructive cleanup.
        try (var connection = dataSource.getConnection()) {
            assertEquals("smartmeal_test", connection.getCatalog());
        }
        // Only the isolated Testcontainers database is used.
        recipeRepository.deleteAll();
        ingredientRepository.deleteAll();
    }

    @Test
    void ingredientCrud_shouldPersistAndMapDefaultUnit() {
        var created = ingredientService.createIngredient(ingredientRequest());
        assertNotNull(created.id());
        assertEquals(UnitType.G, created.unit(), "IngredientMapper must map defaultUnit to unit");
        assertEquals(created, ingredientService.getIngredientById(created.id()));
        assertTrue(ingredientService.searchIngredients("KARTOFF").stream()
                .anyMatch(r -> created.id().equals(r.id())));
        assertThrows(DuplicateResourceException.class,
                () -> ingredientService.createIngredient(ingredientRequest()));
        var updated = ingredientService.updateIngredient(created.id(),
                new CreateIngredientRequest("Erdapfel", "Gemüse", UnitType.KG, List.of("Kartoffel")));
        assertEquals(created.id(), updated.id());
        assertEquals(UnitType.KG, ingredientService.getIngredientById(created.id()).unit());
        ingredientService.deleteIngredient(created.id());
        assertThrows(ResourceNotFoundException.class, () -> ingredientService.getIngredientById(created.id()));
    }

    @Test
    void recipeCrud_shouldPersistReplaceAndDeleteChildren() {
        var ingredient = ingredientService.createIngredient(ingredientRequest());
        var created = recipeService.createRecipe(recipeRequest(ingredient.id()));
        assertNotNull(created.id());
        assertNotNull(created.createdAt());
        RecipeResponse initial = recipeService.getRecipeById(created.id());
        assertEquals(2, initial.steps().size());
        assertEquals(1, initial.ingredients().size());
        assertEquals(ingredient.id(), initial.ingredients().getFirst().ingredient().id());
        assertEquals(0, new BigDecimal("200").compareTo(initial.ingredients().getFirst().amount()));
        assertEquals(1, initial.steps().get(0).stepNumber());
        assertEquals(2, initial.steps().get(1).stepNumber());
        assertTrue(recipeService.searchRecipes("SUPPE").stream().anyMatch(r -> created.id().equals(r.id())));
        assertThrows(ResourceInUseException.class, () -> ingredientService.deleteIngredient(ingredient.id()));

        var old = recipeRequest(ingredient.id());
        var update = new CreateRecipeRequest(old.title(), "Aktualisiert", 4, 15, 25, null,
                old.visibility(), List.of(new RecipeIngredientRequest(ingredient.id(),
                new BigDecimal("400"), UnitType.G, false, "Schälen")),
                List.of(new RecipeStepRequest(1, "Neu schälen", 90)));
        recipeService.updateRecipe(created.id(), update);

        var reloaded = recipeService.getRecipeById(created.id());
        assertEquals(4, reloaded.servings());
        assertEquals(15, reloaded.preparationTimeMinutes());
        assertEquals(1, reloaded.steps().size());
        assertEquals("Neu schälen", reloaded.steps().getFirst().instruction());
        assertEquals(90, reloaded.steps().getFirst().durationSeconds());
        assertEquals(1, reloaded.ingredients().size());
        assertEquals(0, new BigDecimal("400").compareTo(reloaded.ingredients().getFirst().amount()));
        assertNotEquals(initial.steps().getFirst().id(), reloaded.steps().getFirst().id());
        assertNotEquals(initial.ingredients().getFirst().id(), reloaded.ingredients().getFirst().id());

        recipeService.deleteRecipe(created.id());
        assertThrows(ResourceNotFoundException.class, () -> recipeService.getRecipeById(created.id()));
        assertFalse(recipeRepository.existsByIngredients_Ingredient_Id(ingredient.id()));
        assertTrue(ingredientRepository.existsById(ingredient.id()));
        ingredientService.deleteIngredient(ingredient.id());
    }

    @Test
    void updateWithMissingIngredient_shouldRollbackEvenAfterFlush() {
        var ingredient = ingredientService.createIngredient(ingredientRequest());
        var created = recipeService.createRecipe(recipeRequest(ingredient.id()));
        var before = recipeService.getRecipeById(created.id());
        var request = new CreateRecipeRequest("Geänderter Titel", "Geändert", 5, 1, 2, null,
                before.visibility(), List.of(new RecipeIngredientRequest(Long.MAX_VALUE,
                BigDecimal.ONE, UnitType.G, false, null)),
                List.of(new RecipeStepRequest(1, "Neu", 20)));
        assertThrows(ResourceNotFoundException.class, () -> recipeService.updateRecipe(created.id(), request));
        var after = recipeService.getRecipeById(created.id());
        assertEquals(before.title(), after.title());
        assertEquals(before.servings(), after.servings());
        assertEquals(before.ingredients(), after.ingredients());
        assertEquals(before.steps(), after.steps());
    }

    @Test
    void duplicateStepNumbers_shouldNotPersistRecipe() {
        var ingredient = ingredientService.createIngredient(ingredientRequest());
        var normal = recipeRequest(ingredient.id());
        var invalid = new CreateRecipeRequest(normal.title(), normal.description(), normal.servings(),
                normal.preparationTimeMinutes(), normal.cookingTimeMinutes(), normal.imageUrl(),
                normal.visibility(), normal.ingredients(),
                List.of(new RecipeStepRequest(1, "Erster Schritt", 10),
                        new RecipeStepRequest(1, "Doppelter Schritt", 20)));
        assertThrows(DuplicateResourceException.class, () -> recipeService.createRecipe(invalid));
        assertTrue(recipeService.getAllRecipe().isEmpty());
    }
}
