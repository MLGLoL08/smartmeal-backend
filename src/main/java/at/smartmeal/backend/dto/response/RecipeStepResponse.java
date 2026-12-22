package at.smartmeal.backend.dto.response;

public record RecipeStepResponse(
        Long id,
        Integer stepNumber,
        String instruction,
        Integer durationSeconds
) {}
