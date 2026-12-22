package at.smartmeal.backend.mapper;

import at.smartmeal.backend.dto.request.RecipeStepRequest;
import at.smartmeal.backend.dto.response.RecipeStepResponse;
import at.smartmeal.backend.entity.RecipeStep;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RecipeStepMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    RecipeStep toEntity(RecipeStepRequest request);

    RecipeStepResponse toResponse(RecipeStep recipeStep);
}
