package com.example.gestion_des_inscriptions.controller.rest;

import com.example.gestion_des_inscriptions.dto.InscriptionRequest;
import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.exception.RessourceIntrouvableException;
import com.example.gestion_des_inscriptions.model.Inscription;
import com.example.gestion_des_inscriptions.model.StatutInscription;
import com.example.gestion_des_inscriptions.service.InscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

/*
 * QUESTION 1.13 : contrôleur REST spécifique à Inscription.
 *
 *   GET    /api/v1/inscriptions                 toutes (filtres optionnels : ?participantId=&evenementId=&statut=)
 *   GET    /api/v1/inscriptions/{id}            une inscription                         (200 / 404)
 *   POST   /api/v1/inscriptions                 création (corps JSON)                   (201 / 400)
 *   PUT    /api/v1/inscriptions/{id}            mise à jour (corps JSON)                (200 / 400 / 404)
 *   DELETE /api/v1/inscriptions/{id}            suppression                             (204 / 404)
 *
 * @RestController = @Controller + @ResponseBody : la valeur renvoyée est convertie en JSON (pas de vue).
 * @RequestBody   : le JSON du corps de la requête → objet Java (ici le DTO InscriptionRequest).
 * ResponseEntity : permet de choisir le code HTTP (201 Created, 204 No Content, 404 Not Found...).
 *
 * -------------------------------------------------------------------------------------
 * POURQUOI VERSIONNER UNE API REST (/api/v1/...) ? (réponse à la question)
 *  1. Faire évoluer l'API SANS CASSER les clients existants : si le format change
 *     (ex. "statut" devient un objet, un champ est renommé ou supprimé), on publie /api/v2 ;
 *     les applications mobiles / partenaires qui appellent /api/v1 continuent de fonctionner.
 *  2. Migration progressive et dépréciation contrôlée : v1 et v2 coexistent pendant une période,
 *     on annonce la fin de v1, les clients migrent à leur rythme.
 *  3. Contrat clair : chaque version a sa documentation (Swagger) ; client et serveur savent
 *     exactement quel format est attendu → moins de bugs, tests et support plus simples.
 *  (Autres façons de versionner : en-tête HTTP "API-Version: 1", paramètre ?version=1, type de média.)
 * -------------------------------------------------------------------------------------
 */
@RestController
@RequestMapping("/api/v1/inscriptions")
@Tag(name = "Inscriptions", description = "CRUD des inscriptions (API REST v1)")
public class InscriptionRestController {

    private final InscriptionService inscriptionService;

    public InscriptionRestController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    @Operation(summary = "Lister les inscriptions", description = "Filtres optionnels : participantId, evenementId, statut")
    public List<Inscription> lister(@RequestParam(required = false) Long participantId,
                                    @RequestParam(required = false) Long evenementId,
                                    @RequestParam(required = false) StatutInscription statut) {
        return inscriptionService.rechercher(participantId, evenementId, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une inscription")
    public Inscription trouver(@PathVariable Long id) {
        return inscriptionService.trouver(id);               // introuvable → 404 (voir @ExceptionHandler)
    }

    @PostMapping
    @Operation(summary = "Créer une inscription", description = "Corps : {\"participantId\":1,\"evenementId\":2,\"statut\":\"CONFIRMEE\"}")
    public ResponseEntity<Inscription> creer(@RequestBody InscriptionRequest requete) {
        Inscription creee = inscriptionService.creer(requete);
        return ResponseEntity.created(URI.create("/api/v1/inscriptions/" + creee.getId())).body(creee);   // 201
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une inscription")
    public Inscription mettreAJour(@PathVariable Long id, @RequestBody InscriptionRequest requete) {
        return inscriptionService.mettreAJour(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une inscription")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        inscriptionService.supprimer(id);
        return ResponseEntity.noContent().build();            // 204
    }

    // --------- Gestion des erreurs : les exceptions du service deviennent des réponses JSON propres ---------

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, String>> introuvable(RessourceIntrouvableException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erreur", e.getMessage()));     // 404
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<Map<String, String>> regleMetier(RegleMetierException e) {
        return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));                      // 400
    }
}

/*
 * =====================================================================================
 * AUTRE CAS : SUJET "BIBLIOTHÈQUE" (11/10/2024) — Q4.1 / 4.2 (même structure)
 * =====================================================================================
 *  @RestController
 *  @RequestMapping("/api/v1/emprunts")
 *  public class EmpruntRestController {
 *      @GetMapping                                   // filtres optionnels par livre, par statut
 *      public List<Emprunt> lister(@RequestParam(required = false) Long livreId,
 *                                  @RequestParam(required = false) StatutEmprunt statut) {
 *          return empruntService.rechercher(livreId, statut);   // stream().filter(e -> livreId == null || ...)
 *      }
 *      @GetMapping("/{id}")    public Emprunt un(@PathVariable Long id) { ... }
 *      @PostMapping            public ResponseEntity<Emprunt> creer(@RequestBody EmpruntRequest r) { ... 201 ... }
 *      @PutMapping("/{id}")    public Emprunt modifier(@PathVariable Long id, @RequestBody EmpruntRequest r) { ... }
 *      @DeleteMapping("/{id}") public ResponseEntity<Void> supprimer(@PathVariable Long id) { ... 204 ... }
 *  }
 *  // Q4.2 : livres disponibles
 *  @GetMapping("/api/v1/livres-disponibles")
 *  public List<Livre> livresDisponibles() { return livreService.listerDisponibles(); }  // findByNombreExemplairesGreaterThan(0)
 *
 *  MVC (@Controller) vs REST (@RestController) :
 *      @ModelAttribute (formulaire)  ↔  @RequestBody (JSON)
 *      return "vue" / "redirect:"    ↔  return objet / ResponseEntity (200, 201, 204, 400, 404)
 *      GET / POST                    ↔  GET, POST, PUT, DELETE
 *
 *  Tester sans navigateur : Swagger UI (http://localhost:8080/swagger-ui.html → "Try it out")
 *  ou : curl -X POST http://localhost:8080/api/v1/inscriptions -H "Content-Type: application/json"
 *            -d "{\"participantId\":1,\"evenementId\":2,\"statut\":\"CONFIRMEE\"}"
 */
