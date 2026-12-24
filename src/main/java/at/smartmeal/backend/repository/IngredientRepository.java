package at.smartmeal.backend.repository;

import at.smartmeal.backend.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<Ingredient> findByNameContainingIgnoreCase(String query);
    @Query(value = """
        SELECT i.*
        FROM ingredients i
        WHERE EXISTS (
            SELECT 1
            FROM jsonb_array_elements_text(i.aliases) AS a(alias)
            WHERE strpos(lower(a.alias), lower(:query)) > 0
        )
        """, nativeQuery = true)
    List<Ingredient> findByAliasesContainsIgnoreCase(@Param("query") String query);
}
