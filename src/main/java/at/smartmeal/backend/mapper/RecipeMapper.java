package at.smartmeal.backend.mapper;

import at.smartmeal.backend.dto.request.CreateRecipeRequest;
import at.smartmeal.backend.dto.response.RecipeResponse;
import at.smartmeal.backend.entity.Recipe;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = {
                RecipeIngredientMapper.class,
                RecipeStepMapper.class
        }
)
public interface RecipeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ingredients", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "sourceUrl", ignore = true)
    @Mapping(target = "sourceLicense", ignore = true)
    @Mapping(target = "attribution", ignore = true)
    @Mapping(target = "reviewed", ignore = true)
    @Mapping(target = "visibility", defaultValue = "PRIVATE")
    @Mapping(source = "preparationTimeMinutes", target = "preparationTime")
    @Mapping(source = "cookingTimeMinutes", target = "cookingTime")
    Recipe toEntity(CreateRecipeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ingredients", ignore = true)
    @Mapping(target = "steps", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "sourceUrl", ignore = true)
    @Mapping(target = "sourceLicense", ignore = true)
    @Mapping(target = "attribution", ignore = true)
    @Mapping(target = "reviewed", ignore = true)
    @Mapping(target = "visibility", defaultValue = "PRIVATE")
    @Mapping(source = "preparationTimeMinutes", target = "preparationTime")
    @Mapping(source = "cookingTimeMinutes", target = "cookingTime")
    void updateEntity(CreateRecipeRequest request, @MappingTarget Recipe recipe);

    @Mapping(source = "preparationTime", target = "preparationTimeMinutes")
    @Mapping(source = "cookingTime", target = "cookingTimeMinutes")
    RecipeResponse toResponse(Recipe recipe);
}