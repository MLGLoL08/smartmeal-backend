package at.smartmeal.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record RecipeStepRequest(
        @NotNull
        @Positive
        Integer stepNumber,

        @NotBlank
        String instruction,

        @PositiveOrZero
        Integer durationSeconds
) {}
