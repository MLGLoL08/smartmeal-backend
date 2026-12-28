package at.smartmeal.backend.support;

import at.smartmeal.backend.dto.request.*;
import at.smartmeal.backend.dto.response.*;
import at.smartmeal.backend.entity.Ingredient;
import at.smartmeal.backend.enums.*;
import java.math.BigDecimal;
import java.util.List;

public final class TestData {
    private TestData() {}

    public static CreateIngredientRequest ingredientRequest() {
        return new CreateIngredientRequest("Erdapfel", "Gemüse", UnitType.G, List.of("Kartoffel"));
    }

    public static Ingredient ingredient(Long id, String name) {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(id);
        ingredient.setName(name);
        ingredient.setCategory("Gemüse");
        ingredient.setDefaultUnit(UnitType.G);
        ingredient.setAliases(List.of("Kartoffel"));
        return ingredient;
    }

    public static IngredientResponse ingredientResponse(Long id, String name) {
        return new IngredientResponse(id, name, "Gemüse", UnitType.G, List.of("Kartoffel"));
    }

    public static CreateRecipeRequest recipeRequest(Long ingredientId) {
        return new CreateRecipeRequest("Kartoffelsuppe", "Testrezept", 2, 10, 20,
                null, RecipeVisibility.PRIVATE,
                List.of(new RecipeIngredientRequest(ingredientId, new BigDecimal("200"),
                        UnitType.G, false, "Schälen")),
                List.of(new RecipeStepRequest(1, "Schälen", 60),
                        new RecipeStepRequest(2, "Kochen", 1200)));
    }

    public static RecipeResponse recipeResponse(Long id) {
        return new RecipeResponse(id, "Kartoffelsuppe", "Testrezept", 2, 10, 20,
                null, RecipeVisibility.PRIVATE, RecipeSource.MANUAL, null, null,
                null, false, null, null,
                List.of(new RecipeIngredientResponse(7L, ingredientResponse(1L, "Erdapfel"),
                        new BigDecimal("200"), UnitType.G, false, "Schälen")),
                List.of(new RecipeStepResponse(8L, 1, "Schälen", 60),
                        new RecipeStepResponse(9L, 2, "Kochen", 1200)));
    }
}
