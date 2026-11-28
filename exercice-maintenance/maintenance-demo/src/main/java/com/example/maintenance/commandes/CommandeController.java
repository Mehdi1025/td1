package com.example.maintenance.commandes;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/*
 * Cas "Spring Security" (Commandes 2024 Q2.3 / Films 2025 Q2.3) :
 *   GET  (consultation des clients et commandes) → PUBLIC
 *   POST (création) et DELETE (suppression)      → utilisateurs AUTHENTIFIÉS uniquement
 * Les règles d'accès ne sont PAS ici : elles sont centralisées dans securite/SecurityConfig.java.
 *
 *   GET    /api/clients
 *   GET    /api/commandes?produit=...
 *   GET    /api/commandes/{id}
 *   POST   /api/commandes          (authentifié : admin/admin en Basic Auth)
 *   DELETE /api/commandes/{id}     (authentifié)
 */
@RestController
@RequestMapping("/api")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @GetMapping("/clients")
    public List<Client> clients() {
        return commandeService.listerClients();
    }

    @GetMapping("/commandes")
    public List<Commande> commandes(@RequestParam(required = false) String produit) {
        return commandeService.rechercher(produit);
    }

    @GetMapping("/commandes/{id}")
    public Commande commande(@PathVariable Long id) {
        return commandeService.trouver(id);
    }

    @PostMapping("/commandes")
    public ResponseEntity<Commande> creer(@RequestBody CommandeRequest requete) {
        Commande creee = commandeService.creer(requete);
        return ResponseEntity.created(URI.create("/api/commandes/" + creee.getId())).body(creee);   // 201
    }

    @DeleteMapping("/commandes/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        commandeService.supprimer(id);
        return ResponseEntity.noContent().build();   // 204
    }
}
