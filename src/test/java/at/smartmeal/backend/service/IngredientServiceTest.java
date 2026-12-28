package at.smartmeal.backend.service;

import at.smartmeal.backend.dto.request.CreateIngredientRequest;
import at.smartmeal.backend.dto.response.IngredientResponse;
import at.smartmeal.backend.entity.Ingredient;
import at.smartmeal.backend.exception.*;
import at.smartmeal.backend.mapper.IngredientMapper;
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
class IngredientServiceTest {
    @Mock IngredientRepository ingredientRepository;
    @Mock RecipeRepository recipeRepository;
    @Mock IngredientMapper ingredientMapper;
    @InjectMocks IngredientService ingredientService;

    @Test
    void createIngredient_shouldReturnCreatedIngredient() {
        // Arrange
        var request = ingredientRequest();
        var entity = ingredient(null, request.name());
        var saved = ingredient(1L, request.name());
        var expected = ingredientResponse(1L, request.name());
        when(ingredientRepository.existsByNameIgnoreCase(request.name())).thenReturn(false);
        when(ingredientMapper.toEntity(request)).thenReturn(entity);
        when(ingredientRepository.save(entity)).thenReturn(saved);
        when(ingredientMapper.toResponse(saved)).thenReturn(expected);

        // Act
        var result = ingredientService.createIngredient(request);

        // Assert
        assertEquals(expected, result);
        verify(ingredientRepository).save(entity);
    }

    @Test
    void createIngredient_shouldRejectDuplicate() {
        var request = ingredientRequest();
        when(ingredientRepository.existsByNameIgnoreCase(request.name())).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> ingredientService.createIngredient(request));
        verify(ingredientRepository, never()).save(any());
        verifyNoInteractions(ingredientMapper);
    }

    @Test
    void getIngredientById_shouldReturnIngredient() {
        var entity = ingredient(1L, "Erdapfel");
        var expected = ingredientResponse(1L, "Erdapfel");
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(ingredientMapper.toResponse(entity)).thenReturn(expected);

        assertEquals(expected, ingredientService.getIngredientById(1L));
    }

    @Test
    void getIngredientById_shouldThrowWhenMissing() {
        when(ingredientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ingredientService.getIngredientById(99L));
    }

    @Test
    void getAllIngredients_shouldMapEveryIngredient() {
        var first = ingredient(1L, "Erdapfel");
        var second = ingredient(2L, "Mehl");
        var firstResponse = ingredientResponse(1L, "Erdapfel");
        var secondResponse = ingredientResponse(2L, "Mehl");
        when(ingredientRepository.findAll()).thenReturn(List.of(first, second));
        when(ingredientMapper.toResponse(first)).thenReturn(firstResponse);
        when(ingredientMapper.toResponse(second)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse), ingredientService.getAllIngredients());
    }

    @Test
    void getAllIngredients_shouldReturnEmptyList() {
        when(ingredientRepository.findAll()).thenReturn(List.of());
        assertTrue(ingredientService.getAllIngredients().isEmpty());
    }

    @Test
    void updateIngredient_shouldUpdateExistingEntityEvenWithSameName() {
        var request = ingredientRequest();
        var existing = ingredient(1L, request.name());
        var expected = ingredientResponse(1L, request.name());
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(ingredientRepository.existsByNameIgnoreCaseAndIdNot(request.name(), 1L)).thenReturn(false);
        when(ingredientRepository.save(existing)).thenReturn(existing);
        when(ingredientMapper.toResponse(existing)).thenReturn(expected);

        assertEquals(expected, ingredientService.updateIngredient(1L, request));
        InOrder order = inOrder(ingredientMapper, ingredientRepository);
        order.verify(ingredientMapper).updateEntity(request, existing);
        order.verify(ingredientRepository).save(existing);
    }

    @Test
    void updateIngredient_shouldRejectDuplicateName() {
        var request = ingredientRequest();
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient(1L, "Mehl")));
        when(ingredientRepository.existsByNameIgnoreCaseAndIdNot(request.name(), 1L)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> ingredientService.updateIngredient(1L, request));
        verify(ingredientRepository, never()).save(any());
        verifyNoInteractions(ingredientMapper);
    }

    @Test
    void updateIngredient_shouldRejectMissingId() {
        when(ingredientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> ingredientService.updateIngredient(99L, ingredientRequest()));
        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void deleteIngredient_shouldDeleteUnusedIngredient() {
        var entity = ingredient(1L, "Erdapfel");
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(recipeRepository.existsByIngredients_Ingredient_Id(1L)).thenReturn(false);
        ingredientService.deleteIngredient(1L);
        verify(ingredientRepository).delete(entity);
    }

    @Test
    void deleteIngredient_shouldRejectUsedIngredient() {
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient(1L, "Erdapfel")));
        when(recipeRepository.existsByIngredients_Ingredient_Id(1L)).thenReturn(true);
        assertThrows(ResourceInUseException.class, () -> ingredientService.deleteIngredient(1L));
        verify(ingredientRepository, never()).delete(any(Ingredient.class));
    }

    @Test
    void deleteIngredient_shouldRejectMissingId() {
        when(ingredientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ingredientService.deleteIngredient(99L));
        verify(ingredientRepository, never()).delete(any(Ingredient.class));
    }

    @Test
    void searchIngredients_shouldCombineNameAndAliasWithoutDuplicates() {
        var first = ingredient(1L, "Kartoffel");
        var second = ingredient(2L, "Erdapfel");
        var firstResponse = ingredientResponse(1L, "Kartoffel");
        var secondResponse = ingredientResponse(2L, "Erdapfel");
        when(ingredientRepository.findByNameContainingIgnoreCase("kart")).thenReturn(List.of(first));
        when(ingredientRepository.findByAliasesContainsIgnoreCase("kart")).thenReturn(List.of(first, second));
        when(ingredientMapper.toResponse(first)).thenReturn(firstResponse);
        when(ingredientMapper.toResponse(second)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse), ingredientService.searchIngredients("kart"));
    }

    @Test
    void searchIngredients_shouldReturnEmptyListWhenNoMatch() {
        when(ingredientRepository.findByNameContainingIgnoreCase("xyz")).thenReturn(List.of());
        when(ingredientRepository.findByAliasesContainsIgnoreCase("xyz")).thenReturn(List.of());
        assertTrue(ingredientService.searchIngredients("xyz").isEmpty());
    }
}
