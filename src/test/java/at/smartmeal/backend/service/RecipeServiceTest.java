package at.smartmeal.backend.service;

import at.smartmeal.backend.dto.request.*;
import at.smartmeal.backend.entity.*;
import at.smartmeal.backend.exception.*;
import at.smartmeal.backend.mapper.*;
import at.smartmeal.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static at.smartmeal.backend.support.TestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {
    @Mock RecipeRepository recipeRepository;
    @Mock IngredientRepository ingredientRepository;
    @Mock RecipeMapper recipeMapper;
    @Mock RecipeIngredientMapper recipeIngredientMapper;
    @Mock RecipeStepMapper recipeStepMapper;
    @InjectMocks RecipeService recipeService;

    // Echte Entities testen die bidirektionalen Beziehungen.
    private void stubChildren(CreateRecipeRequest request, Ingredient ingredient,
                              RecipeIngredient link, RecipeStep first, RecipeStep second) {
        when(ingredientRepository.findById(request.ingredients().getFirst().ingredientId()))
                .thenReturn(Optional.of(ingredient));
        when(recipeIngredientMapper.toEntity(request.ingredients().getFirst())).thenReturn(link);
        when(recipeStepMapper.toEntity(request.steps().get(0))).thenReturn(first);
        when(recipeStepMapper.toEntity(request.steps().get(1))).thenReturn(second);
    }

    private CreateRecipeRequest duplicateStepsRequest() {
        var r = recipeRequest(1L);
        return new CreateRecipeRequest(r.title(), r.description(), r.servings(),
                r.preparationTimeMinutes(), r.cookingTimeMinutes(), r.imageUrl(),
                r.visibility(), r.ingredients(), List.of(r.steps().getFirst(), r.steps().getFirst()));
    }

    @Test
    void createRecipe_shouldLinkIngredientsAndStepsBeforeSaving() {
        var request = recipeRequest(1L);
        var recipe = new Recipe();
        var ingredient = ingredient(1L, "Erdapfel");
        var link = new RecipeIngredient();
        var first = new RecipeStep();
        var second = new RecipeStep();
        var expected = recipeResponse(1L);
        when(recipeRepository.existsByTitleIgnoreCase(request.title())).thenReturn(false);
        when(recipeMapper.toEntity(request)).thenReturn(recipe);
        stubChildren(request, ingredient, link, first, second);
        when(recipeRepository.save(recipe)).thenAnswer(invocation -> {
            assertEquals(List.of(link), recipe.getIngredients());
            assertEquals(List.of(first, second), recipe.getSteps());
            assertSame(recipe, link.getRecipe());
            assertSame(ingredient, link.getIngredient());
            assertSame(recipe, first.getRecipe());
            assertSame(recipe, second.getRecipe());
            return recipe;
        });
        when(recipeMapper.toResponse(recipe)).thenReturn(expected);

        assertEquals(expected, recipeService.createRecipe(request));
        verify(recipeRepository).save(recipe);
    }

    @Test
    void createRecipe_shouldRejectDuplicateTitle() {
        var request = recipeRequest(1L);
        when(recipeRepository.existsByTitleIgnoreCase(request.title())).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> recipeService.createRecipe(request));
        verify(recipeRepository, never()).save(any());
        verifyNoInteractions(recipeMapper, ingredientRepository);
    }

    @Test
    void createRecipe_shouldRejectMissingIngredient() {
        var request = recipeRequest(99L);
        when(recipeMapper.toEntity(request)).thenReturn(new Recipe());
        when(ingredientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> recipeService.createRecipe(request));
        verify(recipeRepository, never()).save(any());
    }

    @Test
    void createRecipe_shouldRejectDuplicateStepNumbersBeforeDatabaseAccess() {
        assertThrows(DuplicateResourceException.class, () -> recipeService.createRecipe(duplicateStepsRequest()));
        verifyNoInteractions(recipeRepository, ingredientRepository);
    }

    @Test
    void getRecipeById_shouldReturnRecipe() {
        var entity = new Recipe();
        var expected = recipeResponse(1L);
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(recipeMapper.toResponse(entity)).thenReturn(expected);
        assertEquals(expected, recipeService.getRecipeById(1L));
    }

    @Test
    void getRecipeById_shouldRejectMissingId() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> recipeService.getRecipeById(99L));
    }

    @Test
    void getAllRecipe_shouldReturnMappedRecipes() {
        var first = new Recipe();
        var second = new Recipe();
        when(recipeRepository.findAll()).thenReturn(List.of(first, second));
        when(recipeMapper.toResponse(first)).thenReturn(recipeResponse(1L));
        when(recipeMapper.toResponse(second)).thenReturn(recipeResponse(2L));
        assertEquals(List.of(recipeResponse(1L), recipeResponse(2L)), recipeService.getAllRecipe());
    }

    @Test
    void getAllRecipe_shouldReturnEmptyList() {
        when(recipeRepository.findAll()).thenReturn(List.of());
        assertTrue(recipeService.getAllRecipe().isEmpty());
    }

    @Test
    void updateRecipe_shouldReplaceChildrenAndFlushBeforeRebuilding() {
        var request = recipeRequest(1L);
        var recipe = new Recipe();
        recipe.setId(5L);
        var oldLink = new RecipeIngredient();
        var oldStep = new RecipeStep();
        recipe.addIngredient(oldLink);
        recipe.addStep(oldStep);
        var link = new RecipeIngredient();
        var first = new RecipeStep();
        var second = new RecipeStep();
        var ingredient = ingredient(1L, "Erdapfel");
        var expected = recipeResponse(5L);
        when(recipeRepository.findById(5L)).thenReturn(Optional.of(recipe));
        when(recipeRepository.existsByTitleIgnoreCaseAndIdNot(request.title(), 5L)).thenReturn(false);
        doAnswer(invocation -> {
            assertTrue(recipe.getIngredients().isEmpty());
            assertTrue(recipe.getSteps().isEmpty());
            assertNull(oldLink.getRecipe());
            assertNull(oldStep.getRecipe());
            return null;
        }).when(recipeRepository).flush();
        stubChildren(request, ingredient, link, first, second);
        when(recipeRepository.save(recipe)).thenReturn(recipe);
        when(recipeMapper.toResponse(recipe)).thenReturn(expected);

        assertEquals(expected, recipeService.updateRecipe(5L, request));
        assertEquals(List.of(link), recipe.getIngredients());
        assertEquals(List.of(first, second), recipe.getSteps());
        assertSame(recipe, link.getRecipe());
        assertSame(ingredient, link.getIngredient());
        assertSame(recipe, first.getRecipe());
        assertSame(recipe, second.getRecipe());
        InOrder order = inOrder(recipeMapper, recipeRepository, recipeIngredientMapper, recipeStepMapper);
        order.verify(recipeMapper).updateEntity(request, recipe);
        order.verify(recipeRepository).flush();
        order.verify(recipeIngredientMapper).toEntity(request.ingredients().getFirst());
        order.verify(recipeRepository).save(recipe);
    }

    @Test
    void updateRecipe_shouldRejectDuplicateTitle() {
        var request = recipeRequest(1L);
        when(recipeRepository.findById(5L)).thenReturn(Optional.of(new Recipe()));
        when(recipeRepository.existsByTitleIgnoreCaseAndIdNot(request.title(), 5L)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> recipeService.updateRecipe(5L, request));
        verify(recipeRepository, never()).flush();
        verify(recipeRepository, never()).save(any());
    }

    @Test
    void updateRecipe_shouldRejectMissingId() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> recipeService.updateRecipe(99L, recipeRequest(1L)));
        verify(recipeRepository, never()).save(any());
    }

    @Test
    void updateRecipe_shouldRejectDuplicateSteps() {
        assertThrows(DuplicateResourceException.class, () -> recipeService.updateRecipe(5L, duplicateStepsRequest()));
        verifyNoInteractions(recipeRepository, ingredientRepository);
    }

    @Test
    void deleteRecipe_shouldDeleteExistingRecipe() {
        var entity = new Recipe();
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        recipeService.deleteRecipe(1L);
        verify(recipeRepository).delete(entity);
    }

    @Test
    void deleteRecipe_shouldRejectMissingId() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> recipeService.deleteRecipe(99L));
        verify(recipeRepository, never()).delete(any(Recipe.class));
    }

    @Test
    void searchRecipes_shouldUsePartialCaseInsensitiveSearch() {
        var entity = new Recipe();
        when(recipeRepository.findByTitleContainingIgnoreCase("SUPPE")).thenReturn(List.of(entity));
        when(recipeMapper.toResponse(entity)).thenReturn(recipeResponse(1L));
        assertEquals(List.of(recipeResponse(1L)), recipeService.searchRecipes("SUPPE"));
    }

    @Test
    void searchRecipes_shouldReturnEmptyList() {
        when(recipeRepository.findByTitleContainingIgnoreCase("xyz")).thenReturn(List.of());
        assertTrue(recipeService.searchRecipes("xyz").isEmpty());
    }
}
