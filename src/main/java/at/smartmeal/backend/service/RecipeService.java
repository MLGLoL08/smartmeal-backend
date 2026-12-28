package at.smartmeal.backend.service;

import at.smartmeal.backend.dto.request.CreateRecipeRequest;
import at.smartmeal.backend.dto.request.RecipeIngredientRequest;
import at.smartmeal.backend.dto.request.RecipeStepRequest;
import at.smartmeal.backend.dto.response.RecipeResponse;
import at.smartmeal.backend.entity.Ingredient;
import at.smartmeal.backend.entity.Recipe;
import at.smartmeal.backend.entity.RecipeIngredient;
import at.smartmeal.backend.entity.RecipeStep;
import at.smartmeal.backend.exception.DuplicateResourceException;
import at.smartmeal.backend.exception.ResourceNotFoundException;
import at.smartmeal.backend.mapper.RecipeIngredientMapper;
import at.smartmeal.backend.mapper.RecipeMapper;
import at.smartmeal.backend.mapper.RecipeStepMapper;
import at.smartmeal.backend.repository.IngredientRepository;
import at.smartmeal.backend.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;

    private final RecipeMapper recipeMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;
    private final RecipeStepMapper recipeStepMapper;

    @Transactional
    public RecipeResponse createRecipe(CreateRecipeRequest request){
        validateSteps(request);
        if(recipeRepository.existsByTitleIgnoreCase(request.title())) {
            throw new DuplicateResourceException("Recipe exists already");
        }
        Recipe recipeEntity = recipeMapper.toEntity(request);
        addIngredients(recipeEntity, request);
        addSteps(recipeEntity, request);
        Recipe savedReq = recipeRepository.save(recipeEntity);
        return recipeMapper.toResponse(savedReq);
    }

    @Transactional(readOnly = true)
    public RecipeResponse getRecipeById(Long id) {
        Recipe recipeById = recipeByIdNotFound(id);
        return recipeMapper.toResponse(recipeById);
    }

    @Transactional(readOnly = true)
    public List<RecipeResponse> getAllRecipe() {
        List<Recipe> allRecipe = recipeRepository.findAll();
        List<RecipeResponse> allRecipeResp = new ArrayList<>();
        for(int i = 0; i < allRecipe.size(); i++) {
            allRecipeResp.add(recipeMapper.toResponse(allRecipe.get(i)));
        }
        return allRecipeResp;
    }

    @Transactional
    public RecipeResponse updateRecipe(Long id, CreateRecipeRequest request) {
        validateSteps(request);
        Recipe recipeById = recipeByIdNotFound(id);

        if(recipeRepository.existsByTitleIgnoreCaseAndIdNot(request.title(), id)) {
            throw new DuplicateResourceException("Recipe with title " + request.title() + " already exists");
        }
        recipeMapper.updateEntity(request, recipeById);

        removeIngredients(recipeById);
        removeSteps(recipeById);

        recipeRepository.flush();

        addIngredients(recipeById, request);
        addSteps(recipeById, request);

        Recipe savedRecipe = recipeRepository.save(recipeById);
        return recipeMapper.toResponse(savedRecipe);
    }

    @Transactional
    public void deleteRecipe(Long id) {
        Recipe recipeById = recipeByIdNotFound(id);
        recipeRepository.delete(recipeById);
    }

    @Transactional(readOnly = true)
    public List<RecipeResponse> searchRecipes(String query) {
        List<Recipe> recipeList = recipeRepository.findByTitleContainingIgnoreCase(query);
        List<RecipeResponse> recipeResList = new ArrayList<>();
        for(Recipe recipe : recipeList) {
            recipeResList.add(recipeMapper.toResponse(recipe));
        }
        return recipeResList;
    }



    private Recipe recipeByIdNotFound(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe with ID " + id + " not found."));
    }

    private void addIngredients(Recipe recipe, CreateRecipeRequest request) {
        for(RecipeIngredientRequest recipeIngredientRequest : request.ingredients()) {
            Ingredient ingredient = ingredientRepository
                    .findById(recipeIngredientRequest.ingredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient not found."));

            RecipeIngredient recipeIngredient = recipeIngredientMapper.toEntity(recipeIngredientRequest);

            recipeIngredient.setIngredient(ingredient);

            recipe.addIngredient(recipeIngredient);
        }
    }

    private void addSteps(Recipe recipe, CreateRecipeRequest request) {
        for(RecipeStepRequest recipeStepRequest : request.steps()) {
            RecipeStep recipeStep = recipeStepMapper.toEntity(recipeStepRequest);
            recipe.addStep(recipeStep);
        }
    }

    private void removeIngredients(Recipe recipe) {
        for (RecipeIngredient ingredient : new ArrayList<>(recipe.getIngredients())) {
            recipe.removeIngredient(ingredient);
        }
    }

    private void removeSteps(Recipe recipe) {
        for (RecipeStep step : new ArrayList<>(recipe.getSteps())) {
            recipe.removeStep(step);
        }
    }

    private void validateSteps(CreateRecipeRequest request) {
        Set<Integer> stepNumbers = new HashSet<>();

        for (RecipeStepRequest step : request.steps()) {
            if (!stepNumbers.add(step.stepNumber())) {
                throw new DuplicateResourceException(
                        "Duplicate step number: " + step.stepNumber()
                );
            }
        }
    }
}

