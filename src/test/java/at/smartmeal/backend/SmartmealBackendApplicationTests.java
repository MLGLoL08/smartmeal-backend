package at.smartmeal.backend;

import at.smartmeal.backend.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;

// Existing context test now also uses the isolated PostgreSQL test database.
class SmartmealBackendApplicationTests extends PostgresIntegrationTest {
    @Test
    void contextLoads() {
    }
}
