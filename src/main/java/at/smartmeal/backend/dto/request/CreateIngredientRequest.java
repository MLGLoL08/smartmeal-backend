package at.smartmeal.backend.dto.request;

import at.smartmeal.backend.enums.UnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;


public record CreateIngredientRequest(
        @Size(max = 100)
        @NotBlank
        String name,

        @Size(max = 100)
        String category,

        @NotNull
        UnitType defaultUnit,

        List<@NotBlank @Size(max = 100) String> aliases)
{}
