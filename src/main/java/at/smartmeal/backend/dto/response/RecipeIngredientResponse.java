package at.smartmeal.backend.dto.response;

import at.smartmeal.backend.enums.UnitType;

import java.math.BigDecimal;

public record RecipeIngredientResponse(
        Long id,
        IngredientResponse ingredient,
        BigDecimal amount,
        UnitType unit,
        boolean optional,
        String preparationNote
) {}
