package com.example.maintenance.commandes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/*
 * TEST D'INTÉGRATION DE LA SÉCURITÉ :
 *   - consultation publique              → 200 sans être connecté
 *   - création sans être connecté        → 401
 *   - création connecté (@WithMockUser)  → 201
 *   - création avec login/mot de passe   → 201 (httpBasic("admin", "admin"))
 * @WithMockUser : simule un utilisateur connecté (dépendance spring-boot-starter-security-test).
 */
@SpringBootTest
@AutoConfigureMockMvc
class CommandeSecuriteIntegrationTest {

    private static final String JSON = "{\"clientId\":1,\"produit\":\"Souris\",\"quantite\":1}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void consultationDesCommandes_estPublique() throws Exception {
        mockMvc.perform(get("/api/commandes")).andExpect(status().isOk());
        mockMvc.perform(get("/api/clients")).andExpect(status().isOk());
    }

    @Test
    void creationSansAuthentification_estRefusee() throws Exception {
        mockMvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content(JSON))
               .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin")
    void creationAuthentifiee_estAcceptee() throws Exception {
        mockMvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content(JSON))
               .andExpect(status().isCreated());
    }

    @Test
    void creationAvecLoginEtMotDePasse_estAcceptee() throws Exception {
        mockMvc.perform(post("/api/commandes")
                        .with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
               .andExpect(status().isCreated());
    }
}
