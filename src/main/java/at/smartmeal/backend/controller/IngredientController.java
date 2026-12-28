package at.smartmeal.backend.controller;

import at.smartmeal.backend.dto.request.CreateIngredientRequest;
import at.smartmeal.backend.dto.response.IngredientResponse;
import at.smartmeal.backend.service.IngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {
    private final IngredientService ingredientService;

    @GetMapping
    public List<IngredientResponse> getAllIngredients() {
        return ingredientService.getAllIngredients();
    }

    @GetMapping("/{id}")
    public IngredientResponse getIngredientById(@PathVariable Long id) {
        return ingredientService.getIngredientById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientResponse createIngredient(@Valid @RequestBody CreateIngredientRequest request) {
        return ingredientService.createIngredient(request);
    }

    @PutMapping("/{id}")
    public IngredientResponse updateIngredient(@PathVariable Long id, @Valid @RequestBody CreateIngredientRequest request) {
        return ingredientService.updateIngredient(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredient(@PathVariable Long id) {
        ingredientService.deleteIngredient(id);
    }

    @GetMapping("/search")
    public List<IngredientResponse> searchIngredient(@RequestParam String query) {
        return ingredientService.searchIngredients(query);
    }
}
