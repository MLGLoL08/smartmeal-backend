package at.smartmeal.backend.mapper;

import at.smartmeal.backend.dto.request.RecipeIngredientRequest;
import at.smartmeal.backend.dto.response.RecipeIngredientResponse;
import at.smartmeal.backend.entity.RecipeIngredient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = IngredientMapper.class)
public interface RecipeIngredientMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    @Mapping(target = "ingredient", ignore = true)
    RecipeIngredient toEntity(RecipeIngredientRequest request);

    RecipeIngredientResponse toResponse(RecipeIngredient recipeIngredient);
}
