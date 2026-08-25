package com.dataanalystagent.sql;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
@Transactional
@Sql("/test-schema.sql")
class SqlQueryToolIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void configureDataSources(DynamicPropertyRegistry registry) {
        registry.add("app.datasource.admin.url", postgres::getJdbcUrl);
        registry.add("app.datasource.admin.username", postgres::getUsername);
        registry.add("app.datasource.admin.password", postgres::getPassword);
        registry.add("app.datasource.readonly.url", postgres::getJdbcUrl);
        registry.add("app.datasource.readonly.username", postgres::getUsername);
        registry.add("app.datasource.readonly.password", postgres::getPassword);
        registry.add("spring.flyway.url", postgres::getJdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @Autowired
    private SqlQueryTool sqlQueryTool;

    // SqlQueryTool is request-scoped; simulate an active request so the scoped proxy resolves.
    @BeforeEach
    void setUpRequestContext() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void tearDownRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void countsAllArtists() {
        List<Map<String, Object>> rows = sqlQueryTool.executeQuery("SELECT COUNT(*) FROM artist");

        assertThat(rows).singleElement().satisfies(row -> assertThat(row.get("count")).isEqualTo(3L));
    }

    @Test
    void countsTracksInRockGenre() {
        List<Map<String, Object>> rows = sqlQueryTool.executeQuery(
                "SELECT COUNT(*) FROM track t JOIN genre g ON t.genre_id = g.genre_id WHERE g.name = 'Rock'");

        assertThat(rows).singleElement().satisfies(row -> assertThat(row.get("count")).isEqualTo(3L));
    }

    @Test
    void rejectsNonSelectStatements() {
        assertThatThrownBy(() -> sqlQueryTool.executeQuery("DELETE FROM artist"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SELECT");
    }
}
