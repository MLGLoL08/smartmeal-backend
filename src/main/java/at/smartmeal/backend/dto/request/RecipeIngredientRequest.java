package at.smartmeal.backend.dto.request;

import at.smartmeal.backend.enums.UnitType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RecipeIngredientRequest(
        @Positive
        @NotNull
        Long ingredientId,

        @NotNull
        @Positive
        @Digits(integer = 9, fraction = 3)
        BigDecimal amount,

        @NotNull
        UnitType unit,

        boolean optional,

        String preparationNote
) {}
