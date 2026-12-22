package at.smartmeal.backend.dto.request;

import at.smartmeal.backend.entity.RecipeIngredient;
import at.smartmeal.backend.entity.RecipeStep;
import at.smartmeal.backend.enums.RecipeVisibility;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateRecipeRequest(
        @NotBlank
        @Size(max = 150)
        String title,

        String description,

        @Positive
        @NotNull
        Integer servings,

        @PositiveOrZero
        Integer preparationTimeMinutes,

        @PositiveOrZero
        Integer cookingTimeMinutes,

        String imageUrl,

        RecipeVisibility visibility,

        @NotEmpty
        @Valid
        List<@NotNull RecipeIngredientRequest> ingredients,

        @NotEmpty
        @Valid
        List<@NotNull RecipeStepRequest> steps
) {}
