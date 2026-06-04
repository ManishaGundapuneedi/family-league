package com.divami.familyleague;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Context load test — verifies the full Spring application context starts cleanly.
 * Requires PostgreSQL to be running locally (same config as development).
 * See src/test/resources/application.properties for test DB config.
 */
@SpringBootTest
class FamilyLeagueApplicationTests {

    @Test
    void contextLoads() {
    }
}
