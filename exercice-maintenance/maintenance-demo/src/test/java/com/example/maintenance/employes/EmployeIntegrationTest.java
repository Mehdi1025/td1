package com.example.maintenance.employes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 * TEST D'INTÉGRATION : vraie application Spring + vraie base H2 (schema.sql + data.sql) +
 * requêtes HTTP simulées avec MockMvc. On vérifie que TOUTES les couches marchent ensemble.
 *
 * Spring Boot 4 : AutoConfigureMockMvc est dans org.springframework.boot.webmvc.test.autoconfigure
 *                 (dépendance spring-boot-starter-webmvc-test)
 * Spring Boot 3 : org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
 */
@SpringBootTest
@AutoConfigureMockMvc
class EmployeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeDao employeDao;

    @Test
    void jdbcTemplate_litLesEmployesDeDataSql() {
        assertThat(employeDao.findAll()).hasSize(5);
    }

    @Test
    void moyenneDesPerformances_ignoreLesNull() throws Exception {
        // data.sql : 8, 6, NULL, 4, NULL → (8 + 6 + 4) / 3 = 6.0
        mockMvc.perform(get("/stats/performance-moyenne"))
               .andExpect(status().isOk())
               .andExpect(content().string("6.0"));
    }

    @Test
    void employesAnciens_estPublic() throws Exception {
        mockMvc.perform(get("/employes/anciens"))
               .andExpect(status().isOk());
    }
}
