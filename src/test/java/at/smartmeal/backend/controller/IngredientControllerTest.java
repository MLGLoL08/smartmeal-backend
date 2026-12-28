package at.smartmeal.backend.controller;

import at.smartmeal.backend.dto.request.CreateIngredientRequest;
import at.smartmeal.backend.exception.*;
import at.smartmeal.backend.service.IngredientService;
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
class IngredientControllerTest {
    private static final String BASE = "/api/ingredients";
    private static final String VALID_JSON = """
            {"name":"Erdapfel","category":"Gemüse","defaultUnit":"G","aliases":["Kartoffel"]}
            """;

    @Mock IngredientService ingredientService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new IngredientController(ingredientService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAll_shouldReturn200AndArray() throws Exception {
        when(ingredientService.getAllIngredients()).thenReturn(List.of(ingredientResponse(1L, "Erdapfel")));
        mvc.perform(get(BASE)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Erdapfel"));
    }

    @Test
    void getById_shouldReturn200() throws Exception {
        when(ingredientService.getIngredientById(1L)).thenReturn(ingredientResponse(1L, "Erdapfel"));
        mvc.perform(get(BASE + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.unit").value("G"));
    }

    @Test
    void getById_shouldReturn404() throws Exception {
        when(ingredientService.getIngredientById(99L)).thenThrow(new ResourceNotFoundException("Missing"));
        mvc.perform(get(BASE + "/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missing"));
    }

    @Test
    void create_shouldReturn201AndPassRequest() throws Exception {
        when(ingredientService.createIngredient(ingredientRequest())).thenReturn(ingredientResponse(1L, "Erdapfel"));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
        verify(ingredientService).createIngredient(ingredientRequest());
    }

    @Test
    void create_shouldReturn400ForBlankName() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"defaultUnit\":\"G\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(ingredientService);
    }

    @Test
    void create_shouldReturn400ForMissingUnit() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Erdapfel\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(ingredientService);
    }

    @Test
    void create_shouldReturn409ForDuplicate() throws Exception {
        when(ingredientService.createIngredient(any(CreateIngredientRequest.class)))
                .thenThrow(new DuplicateResourceException("Duplicate"));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Duplicate"));
    }

    @Test
    void update_shouldReturn200AndPassIdAndBody() throws Exception {
        when(ingredientService.updateIngredient(1L, ingredientRequest())).thenReturn(ingredientResponse(1L, "Erdapfel"));
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        verify(ingredientService).updateIngredient(1L, ingredientRequest());
    }

    @Test
    void update_shouldValidateRequest() throws Exception {
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(ingredientService);
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete(BASE + "/1")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(ingredientService).deleteIngredient(1L);
    }

    @Test
    void delete_shouldReturn409WhenIngredientIsInUse() throws Exception {
        doThrow(new ResourceInUseException("In use")).when(ingredientService).deleteIngredient(1L);
        mvc.perform(delete(BASE + "/1")).andExpect(status().isConflict());
    }

    @Test
    void search_shouldForwardQuery() throws Exception {
        when(ingredientService.searchIngredients("kart")).thenReturn(List.of(ingredientResponse(1L, "Erdapfel")));
        mvc.perform(get(BASE + "/search").param("query", "kart"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        verify(ingredientService).searchIngredients("kart");
    }

    @Test
    void search_shouldReturn400WhenQueryMissing() throws Exception {
        mvc.perform(get(BASE + "/search")).andExpect(status().isBadRequest());
        verifyNoInteractions(ingredientService);
    }
}
