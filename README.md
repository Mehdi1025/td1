# td1 — Correction de l'examen MIAGE du 28/04/2025 (Spring Boot)

**Sujet :** Gestion d'inscriptions à des événements (exercice 1, 14 pts) + Gestion des films (exercice 2, 6 pts).
Les cas des **autres sujets** (Événements 24/10/2024, Accès serveurs, Bibliothèque 11/10/2024, exercice JDBC « utilisateurs ») sont ajoutés **en commentaires en bas des fichiers concernés**, avec explication.

```
td1/
 ├── gestion-des-inscriptions/     ← projet Spring Boot complet (questions 1.1 → 1.16 + bonus @AuditAction)
 ├── docs/EXERCICE2-films.md       ← exercice 2 : commentaires, tests, Spring Security, @AuditAction
 └── exercice-maintenance/         ← LE PETIT EXERCICE de chaque examen (employés, commandes, films, utilisateurs)
      ├── README.md                ← méthode + les 9 cas types (commentaires, @Value, moyenne, tri, JdbcTemplate,
      │                               tests, Spring Security, @SecuredAPI, @AuditAction)
      └── maintenance-demo/        ← projet qui implémente tous ces cas + tests
```

## Lancer le projet

1. IntelliJ : **File → Open** → dossier `gestion-des-inscriptions` (celui qui contient `pom.xml`) → **Trust Project** → attendre Maven.
2. Ouvrir `GestionDesInscriptionsApplication.java` → ▶ **Run**.
3. Navigateur : **http://localhost:8080**

Si la version de Spring Boot `4.2.0` (dans `pom.xml`, balise `<parent>`) n'est pas reconnue, mettre celle proposée par start.spring.io.

| URL | Contenu |
|---|---|
| `/` | accueil |
| `/participants` | liste + ajout + **Se connecter** (1.6, 1.9) |
| `/evenements` · `/evenements/disponibles` | liste + ajout + **S'inscrire** (1.6, 1.10, 1.11) |
| `/inscriptions` | gestion des inscriptions (1.8) |
| `/inscriptions/mes-inscriptions` | inscriptions du participant connecté (consulter / annuler) |
| `/api/v1/inscriptions` | API REST CRUD (1.13) |
| `/inscriptions/evenements-disponibles?dateDebut=2026-12-01&dateFin=2027-01-31` | événements à venir (1.14) |
| `/swagger-ui.html` | documentation Swagger (1.15) |
| console IntelliJ | logs AOP `[AOP] ... exécutée en X ms` (1.16) |
| `logs/audit.log` | journal `@AuditAction` (bonus exercice 2) |

Des participants et événements de test sont créés au premier démarrage (`config/DonneesInitiales.java`).
Pour repartir d'une base vide : arrêter l'appli et supprimer le dossier `data/`.

## Où est chaque question

| Question | Fichier(s) — dans `src/main/java/com/example/gestion_des_inscriptions/` sauf mention |
|---|---|
| 1.1 Projet | `pom.xml`, `src/main/resources/application.properties` |
| 1.2 Entités | `model/Participant.java`, `model/Evenement.java` |
| 1.3 Repositories | `repository/ParticipantRepository.java`, `repository/EvenementRepository.java` |
| 1.4 Services | `service/ParticipantService.java`, `service/EvenementService.java` |
| 1.5 Contrôleurs MVC | `controller/ParticipantController.java`, `controller/EvenementController.java` |
| 1.6 Vues | `templates/participants/*.html`, `templates/evenements/*.html`, `templates/fragments/layout.html` |
| 1.7 Entité Inscription | `model/Inscription.java`, `model/StatutInscription.java` |
| 1.8 Repository / service / contrôleur | `repository/InscriptionRepository.java`, `service/InscriptionService.java`, `controller/InscriptionController.java`, `templates/inscriptions/*.html` |
| 1.9 Connexion (session) | `ParticipantController.connexion`, `controller/SessionAdvice.java` |
| 1.10 Événements disponibles | `EvenementController.disponibles`, `EvenementService.listerDisponibles` |
| 1.11 S'inscrire | `InscriptionController.inscrire`, `InscriptionService.inscrire`, `templates/evenements/liste.html` |
| 1.12 Déconnexion | `ParticipantController.deconnexion`, `templates/fragments/layout.html` |
| 1.13 API REST + versionnement | `controller/rest/InscriptionRestController.java` (réponse « pourquoi versionner » en commentaire), `dto/InscriptionRequest.java` |
| 1.14 Endpoint dates | `controller/rest/EvenementsDisponiblesRestController.java` |
| 1.15 Swagger | `pom.xml` (springdoc), `config/OpenApiConfig.java` |
| 1.16 AOP | `aspect/LoggingAspect.java` |
| Ex. 2 (2.1 → 2.3) | `docs/EXERCICE2-films.md` |
| Ex. 2.4 @AuditAction | `audit/AuditAction.java`, `audit/AuditAspect.java` |

## Où trouver les cas des AUTRES sujets (commentaires en bas des fichiers)

| Idée | Sujet d'origine | Fichier |
|---|---|---|
| Tomcat → Jetty, JdbcTemplate, Security, tests, validation, Lombok | Événements 2024, Accès serveurs, JDBC, Films | bas de `pom.xml` |
| Propriétés configurables (`evenement.capacite.max`, `acces.admin.max`, `registration.deadline`…) | tous | bas de `application.properties` |
| Entité Event / Serveur / Livre, types Java, champ `@Transient` (ancienneté, disponible) | Événements, Accès serveurs, Bibliothèque | bas de `model/Evenement.java` |
| Getters/setters, classe JDBC sans `@Entity`, `Integer` vs `int`, validation | JDBC, général | bas de `model/Participant.java` |
| Relations : Emprunt → Livre, DemandeAcces → Serveur, OneToOne / ManyToMany, option « id simple » | Bibliothèque, Accès serveurs | bas de `model/Inscription.java` |
| Enums simples / avec libellé, `<select>` d'enum | Accès serveurs, Bibliothèque | bas de `model/StatutInscription.java` |
| Catalogue de query methods, `@Query` multi-critère, JdbcTemplate | tous | bas de `repository/EvenementRepository.java` |
| Règles métier R1 → R10 : capacité max, statut interdit, doublon, quota ADMIN, **emprunt avec stock**, moyenne groupée, recherche multi-critère, suppression en cascade, date limite | tous | bas de `service/InscriptionService.java` |
| Filtre de recherche mémorisé en **session**, 3 façons d'afficher une erreur, annotations de paramètres | Accès serveurs | bas de `controller/ParticipantController.java` |
| Liste + recherche, `@ModelAttribute` communs, bonus date limite / ancienneté, actions sur une ligne | Événements, Accès serveurs, Bibliothèque | bas de `controller/EvenementController.java` |
| API REST Emprunts + livres disponibles, MVC vs REST | Bibliothèque | bas de `controller/rest/InscriptionRestController.java` |
| Formulaires de recherche, `th:class` rouge, bouton Emprunter, Map de stats… | tous | bas de `templates/evenements/liste.html` |
| Formulaire : enum, readonly, champs hors objet | tous | bas de `templates/evenements/form.html` |
| Variantes AOP (`@Before`, `@AfterThrowing`, pointcuts) | Films (bonus) | bas de `aspect/LoggingAspect.java` |
