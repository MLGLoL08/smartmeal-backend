package at.smartmeal.backend.service;

import at.smartmeal.backend.dto.request.CreateIngredientRequest;
import at.smartmeal.backend.dto.response.IngredientResponse;
import at.smartmeal.backend.entity.Ingredient;
import at.smartmeal.backend.exception.DuplicateResourceException;
import at.smartmeal.backend.exception.ResourceInUseException;
import at.smartmeal.backend.exception.ResourceNotFoundException;
import at.smartmeal.backend.mapper.IngredientMapper;
import at.smartmeal.backend.repository.IngredientRepository;
import at.smartmeal.backend.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientService {
    private final IngredientRepository ingredientRepository;
    private final IngredientMapper ingredientMapper;
    private final RecipeRepository recipeRepository;

    @Transactional
    public IngredientResponse createIngredient(CreateIngredientRequest request) {
        if(ingredientRepository.existsByNameIgnoreCase(request.name())) {
                throw new DuplicateResourceException("Ingredient with name " + request.name() + " already exists.");
        }
        Ingredient ingEntity = ingredientMapper.toEntity(request);
        Ingredient savedIng = ingredientRepository.save(ingEntity);
        return ingredientMapper.toResponse(savedIng);
    }

    @Transactional(readOnly = true)
    public IngredientResponse getIngredientById(Long id) {
        Ingredient ingById = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ingredient with ID " + id + " not found."
                ));
        return ingredientMapper.toResponse(ingById);
    }

    @Transactional(readOnly = true)
    public List<IngredientResponse> getAllIngredients() {
        List<Ingredient> allIng = ingredientRepository.findAll();
        List<IngredientResponse> allIngResp = new ArrayList<>();
        for(int i = 0; i < allIng.size(); i++) {
            allIngResp.add(ingredientMapper.toResponse(allIng.get(i)));
        }
        return allIngResp;
    }

    @Transactional
    public IngredientResponse updateIngredient(Long id, CreateIngredientRequest request) {
        Ingredient ing = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ingredient with ID " + id + " not found."
                ));
        if(ingredientRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("Ingredient with name " + request.name() + " already exists.");
        }
        ingredientMapper.updateEntity(request, ing);
        Ingredient savedIng = ingredientRepository.save(ing);
        return ingredientMapper.toResponse(savedIng);
    }

    @Transactional
    public void deleteIngredient(Long id) {
        Ingredient ing = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ingredient with ID " + id + " not found."
                ));

        if(recipeRepository.existsByIngredients_Ingredient_Id(id)) {
            throw new ResourceInUseException("Ingredient with ID " + id + " is used in an existing Recipe.");
        }

        ingredientRepository.delete(ing);
    }

    @Transactional(readOnly = true)
    public List<IngredientResponse> searchIngredients(String query) {
        List<Ingredient> ingList = ingredientRepository.findByNameContainingIgnoreCase(query);
        List<Ingredient> ingAliasList = ingredientRepository.findByAliasesContainsIgnoreCase(query);
        List<IngredientResponse> ingResList = new ArrayList<>();
        for(int i = 0; i < ingList.size(); i++) {
            ingResList.add(ingredientMapper.toResponse(ingList.get(i)));
        }
        for(int i = 0; i < ingAliasList.size(); i++) {
            IngredientResponse response = ingredientMapper.toResponse(ingAliasList.get(i));
            if(!ingResList.contains(response)) {
                ingResList.add(response);
            }
        }
        return ingResList;
    }
}
