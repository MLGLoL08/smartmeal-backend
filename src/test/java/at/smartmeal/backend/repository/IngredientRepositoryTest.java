package at.smartmeal.backend.repository;

import at.smartmeal.backend.entity.Ingredient;
import at.smartmeal.backend.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static at.smartmeal.backend.support.TestData.ingredient;
import static org.junit.jupiter.api.Assertions.*;

@Transactional
class IngredientRepositoryTest extends PostgresIntegrationTest {
    @Autowired IngredientRepository repository;

    @Test
    void searchByName_shouldIgnoreCaseAndMatchSubstring() {
        var saved = repository.saveAndFlush(ingredient(null, "Repo-Test-Erdapfel"));
        assertTrue(repository.findByNameContainingIgnoreCase("TEST-ERD").stream()
                .map(Ingredient::getId).anyMatch(saved.getId()::equals));
    }

    @Test
    void searchByAlias_shouldQueryRealPostgresJsonb() {
        var entity = ingredient(null, "Repo-Test-Kartoffel");
        entity.setAliases(List.of("Erdapfel", "Grundbirne"));
        var saved = repository.saveAndFlush(entity);

        assertTrue(repository.findByAliasesContainsIgnoreCase("ERDAP").stream()
                .map(Ingredient::getId).anyMatch(saved.getId()::equals));
        assertTrue(repository.findByAliasesContainsIgnoreCase("grundBIR").stream()
                .map(Ingredient::getId).anyMatch(saved.getId()::equals));
        assertTrue(repository.findByAliasesContainsIgnoreCase("unbekannt123xyz").isEmpty());
    }

    @Test
    void duplicateCheck_shouldIgnoreCaseAndExcludeCurrentId() {
        var saved = repository.saveAndFlush(ingredient(null, "Repo-Test-Mehl"));
        assertTrue(repository.existsByNameIgnoreCase("repo-test-mehl"));
        assertFalse(repository.existsByNameIgnoreCaseAndIdNot("REPO-TEST-MEHL", saved.getId()));
        assertTrue(repository.existsByNameIgnoreCaseAndIdNot("REPO-TEST-MEHL", -1L));
    }
}
