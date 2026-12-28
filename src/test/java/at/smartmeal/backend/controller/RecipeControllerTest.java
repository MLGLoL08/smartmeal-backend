package at.smartmeal.backend.controller;

import at.smartmeal.backend.dto.request.CreateRecipeRequest;
import at.smartmeal.backend.exception.*;
import at.smartmeal.backend.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static at.smartmeal.backend.support.TestData.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RecipeControllerTest {
    private static final String BASE = "/api/recipes";
    private static final String VALID_JSON = """
            {
              "title":"Kartoffelsuppe", "description":"Testrezept",
              "servings":2, "preparationTimeMinutes":10, "cookingTimeMinutes":20,
              "visibility":"PRIVATE",
              "ingredients":[{"ingredientId":1,"amount":200,"unit":"G",
                               "optional":false,"preparationNote":"Schälen"}],
              "steps":[{"stepNumber":1,"instruction":"Schälen","durationSeconds":60},
                       {"stepNumber":2,"instruction":"Kochen","durationSeconds":1200}]
            }
            """;

    @Mock RecipeService recipeService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new RecipeController(recipeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAll_shouldReturn200AndRecipes() throws Exception {
        when(recipeService.getAllRecipe()).thenReturn(List.of(recipeResponse(1L)));
        mvc.perform(get(BASE)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Kartoffelsuppe"));
    }

    @Test
    void getById_shouldReturnNestedIngredientsAndSteps() throws Exception {
        when(recipeService.getRecipeById(1L)).thenReturn(recipeResponse(1L));
        mvc.perform(get(BASE + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients[0].ingredient.name").value("Erdapfel"))
                .andExpect(jsonPath("$.steps[0].durationSeconds").value(60));
    }

    @Test
    void getById_shouldReturn404() throws Exception {
        when(recipeService.getRecipeById(99L)).thenThrow(new ResourceNotFoundException("Missing"));
        mvc.perform(get(BASE + "/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missing"));
    }

    @Test
    void create_shouldReturn201() throws Exception {
        when(recipeService.createRecipe(recipeRequest(1L))).thenReturn(recipeResponse(1L));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        verify(recipeService).createRecipe(recipeRequest(1L));
    }

    @Test
    void create_shouldRejectZeroServings() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("\"servings\":2", "\"servings\":0")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recipeService);
    }

    @Test
    void create_shouldValidateNestedAmount() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("\"amount\":200", "\"amount\":0")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recipeService);
    }

    @Test
    void create_shouldValidateNestedStep() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("\"instruction\":\"Schälen\"", "\"instruction\":\" \"")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recipeService);
    }

    @Test
    void create_shouldReturn409ForDuplicateTitleOrSteps() throws Exception {
        when(recipeService.createRecipe(any(CreateRecipeRequest.class))).thenThrow(new DuplicateResourceException("Duplicate"));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Duplicate"));
    }

    @Test
    void create_shouldReturn404ForMissingIngredient() throws Exception {
        when(recipeService.createRecipe(any(CreateRecipeRequest.class))).thenThrow(new ResourceNotFoundException("Missing ingredient"));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_shouldReturn200AndPassIdAndBody() throws Exception {
        when(recipeService.updateRecipe(1L, recipeRequest(1L))).thenReturn(recipeResponse(1L));
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        verify(recipeService).updateRecipe(1L, recipeRequest(1L));
    }

    @Test
    void update_shouldValidateRequest() throws Exception {
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(recipeService);
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete(BASE + "/1")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(recipeService).deleteRecipe(1L);
    }

    @Test
    void search_shouldForwardQuery() throws Exception {
        when(recipeService.searchRecipes("suppe")).thenReturn(List.of(recipeResponse(1L)));
        mvc.perform(get(BASE + "/search").param("query", "suppe"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        verify(recipeService).searchRecipes("suppe");
    }

    @Test
    void search_shouldReturn400WhenQueryMissing() throws Exception {
        mvc.perform(get(BASE + "/search")).andExpect(status().isBadRequest());
        verifyNoInteractions(recipeService);
    }
}
