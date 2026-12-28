package at.smartmeal.backend.mapper;

import at.smartmeal.backend.dto.request.CreateIngredientRequest;
import at.smartmeal.backend.dto.response.IngredientResponse;
import at.smartmeal.backend.entity.Ingredient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IngredientMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "aliases", defaultExpression = "java(new java.util.ArrayList<>())")
    Ingredient toEntity(CreateIngredientRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "aliases", defaultExpression = "java(new java.util.ArrayList<>())")
    void updateEntity(CreateIngredientRequest request,
                      @MappingTarget Ingredient ingredient);

    @Mapping(source = "defaultUnit", target = "unit")
    IngredientResponse toResponse(Ingredient ingredient);
}
