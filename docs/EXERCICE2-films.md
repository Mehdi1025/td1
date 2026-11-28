# Exercice 2 — Gestion des films (6 pts) : méthode et code modèle

Le code de départ est dans un dépôt GitLab à cloner le jour de l'examen. Les noms ci-dessous (`Film`, `FilmService`, `FilmRepository`, `FilmController`, champs `titre`, `realisateur`, `annee`) sont **à adapter** à ceux du projet.

```bash
git clone https://gitlab.com/examen-miage-2/exercice2-fa-2025.git
```

Ouvrir dans IntelliJ (File → Open → Trust Project), lancer une fois, puis lire dans l'ordre :
`pom.xml` → `application.properties` → entité → repository → service → contrôleur → vues.

---

## 2.1 — Commenter les erreurs / mauvaises pratiques

Format : un commentaire court **au-dessus** de la ligne concernée, par exemple `// PROBLÈME : ...` ou `// AMÉLIORATION : ...`.

| À repérer | Commentaire à écrire |
|---|---|
| `new FilmService()` / `new FilmRepository...` dans une classe | `// PROBLÈME : couplage fort, pas d'injection de dépendances → injecter par constructeur` |
| `@Autowired private FilmService service;` | `// AMÉLIORATION : préférer l'injection par constructeur (final, testable)` |
| Le contrôleur appelle directement le repository / contient des règles | `// PROBLÈME : logique métier dans le contrôleur → la mettre dans le service` |
| SQL construit par concaténation (`"... WHERE titre = '" + t + "'"`) | `// PROBLÈME : injection SQL → requête paramétrée (?), @Query + @Param ou query method` |
| `catch (Exception e) {}` / `e.printStackTrace()` | `// PROBLÈME : erreur avalée, l'utilisateur n'est pas prévenu` |
| `findById(id).get()` sans test | `// PROBLÈME : NoSuchElementException si l'id n'existe pas → orElseThrow(...) avec message` |
| Valeur en dur (taille max, année min, URL, mot de passe) | `// PROBLÈME : valeur en dur → application.properties + @Value` |
| Lien `GET /films/supprimer/3` | `// PROBLÈME : une suppression ne doit pas être un GET → POST/DELETE` |
| Pas de `redirect:` après un POST | `// PROBLÈME : F5 renvoie le formulaire (doublon) → pattern PRG` |
| `@RestController` qui renvoie un nom de vue | `// PROBLÈME : @RestController renvoie du texte → @Controller pour Thymeleaf` |
| Entité sans constructeur vide / champs `public` | `// PROBLÈME : JPA exige un constructeur vide ; champs private + getters/setters` |
| `int` pour une valeur qui peut être absente | `// PROBLÈME : int vaut 0 par défaut → Integer` |
| Enum sans `@Enumerated(EnumType.STRING)` | `// PROBLÈME : stocké en ORDINAL (0,1,2) → fragile si on change l'ordre` |
| Aucune validation (titre vide, année négative) | `// AMÉLIORATION : valider dans le service (ou @NotBlank/@Min + @Valid)` |
| Recherche qui charge tout puis filtre en Java | `// AMÉLIORATION : filtrer en base (query method findByTitreContainingIgnoreCase)` |
| Mot de passe / identifiants en clair dans le code | `// PROBLÈME DE SÉCURITÉ : identifiants en clair` |

---

## 2.2 — Tests unitaires et d'intégration

### Dépendances (dans `<dependencies>`)
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>      <!-- JUnit 5 + Mockito + AssertJ -->
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc-test</artifactId> <!-- MockMvc (Spring Boot 4) -->
    <scope>test</scope>
</dependency>
```
Les tests vont dans `src/test/java/...` (même package que la classe testée). Lancer : clic droit sur la classe de test → **Run**.

### Test UNITAIRE du service (sans Spring, sans base : le repository est simulé avec Mockito)
```java
package com.example.films.service;

import com.example.films.model.Film;
import com.example.films.repository.FilmRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmServiceTest {

    @Mock
    private FilmRepository filmRepository;      // faux repository

    @InjectMocks
    private FilmService filmService;            // vrai service, qui reçoit le faux repository

    @Test
    void ajouterUnFilm_appelleSave() {
        Film film = new Film();
        film.setTitre("Inception");
        when(filmRepository.save(any(Film.class))).thenReturn(film);

        Film resultat = filmService.ajouter(film);

        assertThat(resultat.getTitre()).isEqualTo("Inception");
        verify(filmRepository, times(1)).save(film);       // le service a bien enregistré
    }

    @Test
    void rechercherParTitre_renvoieLesFilmsTrouves() {
        Film f = new Film();
        f.setTitre("Interstellar");
        when(filmRepository.findByTitreContainingIgnoreCase("inter")).thenReturn(List.of(f));

        List<Film> resultat = filmService.rechercher("inter");

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getTitre()).isEqualTo("Interstellar");
    }
}
```
Principe d'un test : **Arrange** (préparer) → **Act** (appeler) → **Assert** (vérifier).
Test unitaire = une classe isolée (dépendances simulées). Test d'intégration = plusieurs couches réelles ensemble.

### Test D'INTÉGRATION (vraie application Spring + vraie base H2 + requêtes HTTP simulées)
```java
package com.example.films;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;  // Spring Boot 4
// Spring Boot 3 : import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FilmControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;          // dans un test, l'injection par attribut est acceptée

    @Test
    void listeDesFilms_affichePage() throws Exception {
        mockMvc.perform(get("/films"))
               .andExpect(status().isOk())
               .andExpect(view().name("films/liste"))
               .andExpect(model().attributeExists("films"));
    }

    @Test
    void ajoutDunFilm_redirigeVersLaListe() throws Exception {
        mockMvc.perform(post("/films")
                        .param("titre", "Dune")
                        .param("realisateur", "Villeneuve")
                        .param("annee", "2021"))
               .andExpect(status().is3xxRedirection())
               .andExpect(redirectedUrl("/films"));
    }

    @Test
    void recherche_renvoieLeFilm() throws Exception {
        mockMvc.perform(get("/films").param("titre", "Dune"))
               .andExpect(status().isOk());
    }
}
```
Avec Spring Security activé (2.3), ajouter `@WithMockUser` (dépendance `spring-boot-starter-security-test`) sur les tests des actions protégées, et `.with(csrf())` sur les POST.

---

## 2.3 — Spring Security : seuls les utilisateurs authentifiés ajoutent / suppriment

### Dépendance
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```
⚠️ Sans configuration, **toute** l'application devient protégée (utilisateur `user`, mot de passe affiché dans la console). On configure donc précisément :

### `config/SecurityConfig.java`
```java
package com.example.films.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // ajout et suppression : authentification obligatoire
                .requestMatchers("/films/nouveau", "/films/*/supprimer").authenticated()
                .requestMatchers(HttpMethod.POST, "/films/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/films/**", "/api/**").authenticated()
                // tout le reste (liste, recherche, CSS) : libre
                .anyRequest().permitAll())
            .formLogin(Customizer.withDefaults())                      // page /login fournie par Spring
            .logout(logout -> logout.logoutSuccessUrl("/films"));      // POST /logout
        return http.build();
    }

    // Utilisateurs en mémoire (suffisant pour l'examen). {noop} = mot de passe non chiffré.
    @Bean
    public UserDetailsService utilisateurs() {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password("{noop}admin").roles("ADMIN").build(),
                User.withUsername("user").password("{noop}user").roles("USER").build());
    }
}
```
- Les formulaires Thymeleaf avec `th:action` incluent **automatiquement** le jeton CSRF.
- Bouton de déconnexion : `<form th:action="@{/logout}" method="post"><button>Se déconnecter</button></form>`.
- Variante par rôle : `.hasRole("ADMIN")` à la place de `.authenticated()`.
- Mot de passe chiffré (meilleure pratique) : bean `PasswordEncoder` → `new BCryptPasswordEncoder()` et `password(encoder.encode("admin"))`.

---

## 2.4 (bonus) — Annotation `@AuditAction` + Spring AOP

Code complet et commenté dans le projet `gestion-des-inscriptions` :
- `audit/AuditAction.java` : l'annotation (`@Target(METHOD)`, `@Retention(RUNTIME)`)
- `audit/AuditAspect.java` : l'aspect `@AfterReturning("@annotation(auditAction)")` qui écrit dans `logs/audit.log` le **nom de la méthode** + la **date/heure**
- utilisation : `@AuditAction("Ajout d'un film")` au-dessus de `FilmService.ajouter(...)` et `supprimer(...)`
- dépendance : `spring-boot-starter-aspectj` (Spring Boot 4) / `spring-boot-starter-aop` (Spring Boot 3)

Exemple de ligne écrite :
```
2026-11-28 10:42:13 | FilmService.ajouter | Ajout d'un film
```
