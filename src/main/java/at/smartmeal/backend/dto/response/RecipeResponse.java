package at.smartmeal.backend.dto.response;

import at.smartmeal.backend.enums.RecipeSource;
import at.smartmeal.backend.enums.RecipeVisibility;

import java.time.Instant;
import java.util.List;

public record RecipeResponse(
        Long id,
        String title,
        String description,
        Integer servings,
        Integer preparationTimeMinutes,
        Integer cookingTimeMinutes,
        String imageUrl,
        RecipeVisibility visibility,
        RecipeSource source,
        String sourceUrl,
        String sourceLicense,
        String attribution,
        boolean reviewed,
        Instant createdAt,
        Instant updatedAt,
        List<RecipeIngredientResponse> ingredients,
        List<RecipeStepResponse> steps
) {}