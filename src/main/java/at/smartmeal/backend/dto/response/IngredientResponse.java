package at.smartmeal.backend.dto.response;

import at.smartmeal.backend.enums.UnitType;

import java.util.List;

public record IngredientResponse(
        Long id,
        String name,
        String category,
        UnitType unit,
        List<String> aliases
) {}
