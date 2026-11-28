package com.example.maintenance.securite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Bonus @SecuredAPI : le token de application.properties (api.token) est exigé dans le header Authorization
@SpringBootTest
@AutoConfigureMockMvc
class SecuredApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sansToken_401() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    void mauvaisToken_401() throws Exception {
        mockMvc.perform(get("/api/admin/stats").header("Authorization", "Bearer faux"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    void bonToken_200() throws Exception {
        mockMvc.perform(get("/api/admin/stats").header("Authorization", "Bearer secret-token-123"))
               .andExpect(status().isOk());
    }
}
