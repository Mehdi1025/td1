# Exercice « maintenance » (le petit exercice : 5 à 8 pts) — méthode + tous les cas

Ce dossier contient :
- **ce guide** : comment résoudre chaque type de question ;
- **`maintenance-demo/`** : un projet Spring Boot qui **implémente tous les cas** (code commenté + tests), à ouvrir dans IntelliJ et à copier-adapter le jour J.

## Les sujets déjà tombés (même format à chaque fois)

| Examen | Exercice | Questions |
|---|---|---|
| 24/10/2024 | **Gestion des employés** (8 pts) | clone + commentaires · employés > 5 ans · externaliser 5 ans (`@Value`) · performance moyenne en ignorant les non renseignées · **JdbcTemplate** |
| 11/10/2024 | **Gestion des commandes** (5 pts) | clone + commentaires · tests unitaires + intégration · **Spring Security** (création réservée aux authentifiés, consultation publique) · bonus **`@SecuredAPI`** (token dans le header) |
| 28/04/2025 | **Gestion des films** (6 pts) | clone + commentaires · tests · Spring Security (ajout/suppression réservés) · bonus **`@AuditAction`** (journal fichier) |
| 2026 | **Gestion des utilisateurs** | clone + commentaires · actifs + mot de passe > N jours (`@Value`) · tri par dernière connexion · moyenne des échecs (null ignorés) · **JdbcTemplate** |

Deux familles :
- **Famille A — « JDBC »** (employés, utilisateurs) → cas 1 à 5 → dossier `employes/` du projet démo.
- **Famille B — « JPA + sécurité »** (commandes, films) → cas 1, 6, 7, 8, 9 → dossiers `commandes/`, `securite/`, `audit/`.

---

## Démarrage le jour J (5 minutes)

```bash
git clone <url-du-depot>
```
1. IntelliJ : **File → Open** → dossier cloné → **Trust Project** → attendre Maven → ▶ **Run**.
2. Si ça ne démarre pas : **lire la console** (`ERROR`, dernière ligne `Caused by:`) — corriger d'abord ce qui empêche de démarrer (c'est souvent une des « erreurs » à commenter).
3. Lire dans cet ordre : `pom.xml` → `application.properties` → `schema.sql` / `data.sql` (ou entités) → DAO/Repository → Service → Controller.
4. Tester les URL existantes dans le navigateur (`/employes`, `/films`, `/commandes`...).

---

## CAS 1 — « Ajoutez des commentaires concis pour expliquer les problèmes »

Écrire **au-dessus de la ligne** : `// PROBLÈME : <quoi> → <correction>`. Exemple complet et réaliste : `maintenance-demo/.../employes/avant/EmployeDaoJdbcClassique.java`.

| Ce que tu vois | Commentaire à écrire |
|---|---|
| `DriverManager.getConnection(...)` sans `close()` / sans `try (...)` | `// PROBLÈME : connexion jamais fermée → fuite de ressources (try-with-resources ou JdbcTemplate)` |
| `"... WHERE nom = '" + nom + "'"` | `// PROBLÈME : injection SQL → requête paramétrée (?)` |
| URL / login / mot de passe de la base dans le code | `// PROBLÈME : configuration en dur → application.properties` |
| `catch (...) { e.printStackTrace(); }` ou `catch` vide | `// PROBLÈME : exception avalée, l'appelant ne sait pas que ça a échoué` |
| `rs.getInt("x")` sur une colonne qui peut être NULL / champ `int` | `// PROBLÈME : NULL devient 0 → résultats faux (Integer + rs.getObject(col, Integer.class))` |
| `somme / liste.size()` | `// PROBLÈME : division par zéro si vide + division entière (caster en double)` |
| Moyenne qui compte les valeurs absentes | `// PROBLÈME : les valeurs non renseignées faussent la moyenne → les ignorer` |
| Valeur métier en dur (`5`, `100`, `90`) | `// PROBLÈME : valeur en dur → application.properties + @Value` |
| Mapping `rs.getXxx` copié dans chaque méthode | `// AMÉLIORATION : un seul RowMapper réutilisé` |
| `return null;` | `// PROBLÈME : risque de NullPointerException → Optional` |
| `findById(id).get()` | `// PROBLÈME : NoSuchElementException si l'id n'existe pas → orElseThrow(...)` |
| `new XxxService()` / `new XxxDao()` dans une classe | `// PROBLÈME : couplage fort, pas d'injection de dépendances → constructeur` |
| `@Autowired` sur un attribut | `// AMÉLIORATION : injection par constructeur (final, testable)` |
| Contrôleur qui appelle le repository / contient des règles | `// PROBLÈME : logique métier dans le contrôleur → service` |
| Charger toute la table puis filtrer en Java | `// AMÉLIORATION : filtrer en SQL (WHERE / query method)` |
| `GET /xxx/supprimer/3` | `// PROBLÈME : une suppression ne doit pas être un GET → POST / DELETE` |
| Pas de `redirect:` après un POST | `// PROBLÈME : F5 renvoie le formulaire (doublon) → PRG` |
| Entité sans constructeur vide, champs `public` | `// PROBLÈME : JPA exige un constructeur vide ; champs private + getters/setters` |
| Enum sans `@Enumerated(EnumType.STRING)` | `// PROBLÈME : stocké en ORDINAL → fragile` |
| Mot de passe en clair (table, JSON, code) | `// PROBLÈME DE SÉCURITÉ : mot de passe en clair / exposé` |
| Aucune validation (champ vide, quantité ≤ 0) | `// AMÉLIORATION : valider dans le service` |

---

## CAS 2 — « Ajoutez une fonctionnalité … avec une valeur configurable (`@Value`) »

**Employés** : employés avec **plus de 5 ans** d'ancienneté, puis « externalisez 5 ans ».
**Utilisateurs** : actifs dont le mot de passe a **plus de N jours** (`utilisateur.password.duree.max`).

**Raisonnement :** « plus de N ans/jours » = « date **avant** (aujourd'hui − N) ». On calcule la date limite en Java (service), la requête fait un `<`.

```properties
employe.anciennete.min=5
utilisateur.password.duree.max=90
```
```java
// Service
public EmployeService(EmployeDao employeDao, @Value("${employe.anciennete.min:5}") int ancienneteMin) { ... }

public List<Employe> listerAnciens() {
    LocalDate dateLimite = LocalDate.now().minusYears(ancienneteMin);      // jours : minusDays(n)
    return employeDao.findEmbauchesAvant(dateLimite);
}
```
```java
// DAO (JdbcTemplate)
jdbcTemplate.query("SELECT * FROM employees WHERE date_embauche < ?", EMPLOYE_MAPPER, dateLimite);
// Utilisateurs : "SELECT * FROM utilisateurs WHERE actif = TRUE AND date_modification_mdp < ?"
```
- Import : `org.springframework.beans.factory.annotation.Value` (**pas** Lombok).
- `${...}` obligatoire ; `:5` = valeur par défaut.
- S'il manque la colonne : l'ajouter dans `schema.sql` (« en adaptant la table si nécessaire »).
- Fichiers : `EmployeService.listerAnciens`, `EmployeDao.findEmbauchesAvant`.

---

## CAS 3 — « Calculez la moyenne … en ignorant les entrées non renseignées »

**Version SQL** (AVG ignore déjà les NULL) :
```java
Double moyenne = jdbcTemplate.queryForObject(
    "SELECT AVG(CAST(performance AS DOUBLE)) FROM employees WHERE performance IS NOT NULL", Double.class);
return moyenne != null ? moyenne : 0.0;           // aucune valeur → 0
```
**Version Java** :
```java
return dao.findAll().stream()
        .map(Employe::getPerformance)
        .filter(Objects::nonNull)                 // ignore les non renseignées
        .mapToInt(Integer::intValue)
        .average()
        .orElse(0.0);
```
- Le champ doit être `Integer` (pas `int`), et le mapping `rs.getObject("performance", Integer.class)`.
- « L'endpoint REST est déjà mis à disposition » → écrire **seulement la méthode du service**, avec le **nom exact** appelé par le contrôleur.
- Fichiers : `EmployeService.performanceMoyenne` / `performanceMoyenneEnJava`, test `EmployeServiceTest`.

---

## CAS 4 — « Triez … par date décroissante »

```java
// SQL
jdbcTemplate.query("SELECT * FROM employees WHERE actif = TRUE ORDER BY derniere_connexion DESC NULLS LAST", MAPPER);

// Java
liste.stream()
     .filter(e -> Boolean.TRUE.equals(e.getActif()))
     .sorted(Comparator.comparing(Employe::getDerniereConnexion, Comparator.nullsLast(Comparator.reverseOrder())))
     .toList();
```
`NULLS LAST` : les « jamais connectés » à la fin. JPA : `findByActifTrueOrderByDerniereConnexionDesc()`.

---

## CAS 5 — « Remplacez l'API JDBC classique par JdbcTemplate »

Comparer `employes/avant/EmployeDaoJdbcClassique.java` (avant) et `employes/EmployeDao.java` (après).

1. Dépendance `spring-boot-starter-jdbc` (déjà incluse si `spring-boot-starter-data-jpa`).
2. `spring.datasource.url` dans `application.properties` = **la même URL** que celle écrite en dur dans l'ancien DAO.
3. Remplacer les constantes de connexion par l'injection :
   ```java
   private final JdbcTemplate jdbcTemplate;
   public EmployeDao(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }
   ```
4. Écrire **un** `RowMapper` (le bloc `rs.getXxx` de l'ancien code).
5. Convertir chaque méthode **en gardant son nom et son type de retour** (le service ne doit pas changer) :

| JDBC classique | JdbcTemplate |
|---|---|
| `executeQuery` + `while (rs.next())` | `jdbcTemplate.query(sql, MAPPER, params...)` |
| un seul résultat | `query(...).stream().findFirst()` (pas `queryForObject` avec RowMapper : exception si vide) |
| `COUNT` / `AVG` / `MAX` | `jdbcTemplate.queryForObject(sql, Long.class / Double.class, params...)` |
| `executeUpdate` (INSERT/UPDATE/DELETE) | `jdbcTemplate.update(sql, params...)` |
| `try/catch SQLException` | plus rien (DataAccessException non vérifiée) |

6. Supprimer les imports `java.sql.*` devenus inutiles ; retester **toutes** les URL existantes.

---

## CAS 6 — « Ajoutez des tests unitaires et des tests d'intégration »

Dépendances (`scope test`) : `spring-boot-starter-test`, `spring-boot-starter-webmvc-test` (Spring Boot 4), `spring-boot-starter-security-test` (si Security).
Les tests vont dans `src/test/java/<même package>` ; lancer : clic droit → **Run**.

| | Test unitaire | Test d'intégration |
|---|---|---|
| Teste | **une** classe (le service) | **toute** l'appli (contrôleur → service → base) |
| Dépendances | **simulées** (Mockito `mock()` / `@Mock` + `@InjectMocks`) | **réelles** (`@SpringBootTest`) |
| Outil | `when(...).thenReturn(...)`, `verify(...)` | `MockMvc` : `perform(get/post)` + `andExpect(status()...)` |
| Exemples | `EmployeServiceTest`, `CommandeServiceTest` | `EmployeIntegrationTest`, `CommandeSecuriteIntegrationTest` |

Quoi tester (« fonctionnalités principales ») : l'**ajout** (cas normal + cas refusé), la **recherche**, la **liste**, une **règle métier**, et la **sécurité** (refus sans connexion).

Imports Spring Boot 4 : `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc` (Spring Boot 3 : `org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc`). Mock d'un bean dans un test Spring : `@MockitoBean` (remplace l'ancien `@MockBean`).

---

## CAS 7 — « Intégrez Spring Security : seuls les authentifiés peuvent créer / ajouter / supprimer »

Fichier : `securite/SecurityConfig.java`.
1. Dépendance `spring-boot-starter-security` (⚠️ sans config, **tout** devient protégé).
2. Un bean `SecurityFilterChain` : règles **de la plus précise à la plus générale** :
   ```java
   .authorizeHttpRequests(auth -> auth
       .requestMatchers(HttpMethod.POST, "/api/commandes", "/api/commandes/**").authenticated()   // créer
       .requestMatchers(HttpMethod.DELETE, "/api/commandes/**").authenticated()                   // supprimer
       .anyRequest().permitAll())                                                                 // consulter : public
   .httpBasic(Customizer.withDefaults())          // API REST
   // .formLogin(Customizer.withDefaults())       // appli avec pages Thymeleaf (page /login fournie)
   ```
3. Utilisateurs en mémoire : `InMemoryUserDetailsManager` avec `User.withUsername("admin").password("{noop}admin").roles("ADMIN")`.
4. CSRF : désactivé pour une API REST ; **gardé** pour une appli Thymeleaf (`th:action` ajoute le jeton).
5. Films (pages MVC) : protéger `GET /films/nouveau` + tous les `POST /films/**` ; déconnexion : `<form th:action="@{/logout}" method="post">`.
6. Tester : `curl -u admin:admin -X POST ...` ou le test `CommandeSecuriteIntegrationTest`.

---

## CAS 8 — Bonus « annotation `@SecuredAPI` + token dans le header `Authorization` (Spring AOP) »

Fichiers : `securite/SecuredAPI.java`, `securite/SecuredApiAspect.java`, `securite/TokenInvalideException.java`, `securite/AdminApiController.java`.
1. Annotation `@Target({TYPE, METHOD}) @Retention(RUNTIME)`.
2. Token dans `application.properties` : `api.token=secret-token-123` → `@Value("${api.token}")`.
3. Aspect `@Before("@within(...SecuredAPI) || @annotation(...SecuredAPI)")` : lire le header avec `RequestContextHolder` → comparer → sinon exception `@ResponseStatus(UNAUTHORIZED)`.
4. Mettre `@SecuredAPI` sur le contrôleur à protéger (et le laisser en `permitAll` dans Spring Security).
5. Tester : `curl -H "Authorization: Bearer secret-token-123" http://localhost:8080/api/admin/stats` (sans header → 401). Test : `SecuredApiIntegrationTest`.

---

## CAS 9 — Bonus « annotation `@AuditAction` : journaliser dans un fichier (Spring AOP) »

Fichiers : `audit/AuditAction.java`, `audit/AuditAspect.java` ; utilisation dans `CommandeService.creer/supprimer`.
1. Annotation sur les méthodes (`@Target(METHOD) @Retention(RUNTIME)`), avec une description optionnelle.
2. Aspect `@AfterReturning("@annotation(auditAction)")` : écrit `date heure | Classe.methode | description` dans `logs/audit.log` (`Files.writeString(..., CREATE, APPEND)`).
3. Placer `@AuditAction("Ajout d'un film")` sur `FilmService.ajouter(...)` et `supprimer(...)`.
4. Dépendance AOP : `spring-boot-starter-aspectj` (Spring Boot 4) / `spring-boot-starter-aop` (Spring Boot 3).

---

## Lancer le projet démo

IntelliJ : **File → Open** → `exercice-maintenance/maintenance-demo` → ▶ `MaintenanceDemoApplication`.

| URL | Cas |
|---|---|
| `http://localhost:8080/employes` | JdbcTemplate |
| `http://localhost:8080/employes/anciens` | cas 2 (`employe.anciennete.min`) |
| `http://localhost:8080/stats/performance-moyenne` | cas 3 (doit afficher `6.0`) |
| `http://localhost:8080/employes/actifs/par-derniere-connexion` | cas 4 |
| `GET /api/commandes`, `GET /api/clients` | consultation publique (cas 7) |
| `POST /api/commandes` (login `admin` / `admin`) | création protégée (cas 7) |
| `GET /api/admin/stats` + header `Authorization: Bearer secret-token-123` | cas 8 |
| fichier `logs/audit.log` | cas 9 |

Tests : clic droit sur `src/test/java` → **Run 'All Tests'**.
Si la version Spring Boot `4.2.0` du `pom.xml` n'est pas reconnue, mettre celle de start.spring.io.
