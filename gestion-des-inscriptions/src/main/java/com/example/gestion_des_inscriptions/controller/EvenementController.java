package com.example.gestion_des_inscriptions.controller;

import com.example.gestion_des_inscriptions.model.Evenement;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.service.EvenementService;
import com.example.gestion_des_inscriptions.service.InscriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;

/*
 * QUESTION 1.5 / 1.6 : contrôleur MVC des événements (liste + ajout)
 * QUESTION 1.10      : après connexion, liste des événements DISPONIBLES (à venir)
 * QUESTION 1.11      : la vue affiche le bouton "S'inscrire" (traité par InscriptionController)
 */
@Controller
@RequestMapping("/evenements")
public class EvenementController {

    private final EvenementService evenementService;
    private final InscriptionService inscriptionService;

    public EvenementController(EvenementService evenementService, InscriptionService inscriptionService) {
        this.evenementService = evenementService;
        this.inscriptionService = inscriptionService;
    }

    // 1.6 : tous les événements → GET /evenements
    @GetMapping
    public String liste(@SessionAttribute(name = SessionAdvice.PARTICIPANT_CONNECTE, required = false) Participant participantConnecte,
                        Model model) {
        return afficher(evenementService.listerTous(), "Tous les événements", participantConnecte, model);
    }

    // 1.10 : événements disponibles (date >= aujourd'hui) → GET /evenements/disponibles
    @GetMapping("/disponibles")
    public String disponibles(@SessionAttribute(name = SessionAdvice.PARTICIPANT_CONNECTE, required = false) Participant participantConnecte,
                              Model model) {
        return afficher(evenementService.listerDisponibles(null, null), "Événements disponibles", participantConnecte, model);
    }

    // 1.6 : formulaire d'ajout → GET /evenements/nouveau
    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("evenement", new Evenement());
        return "evenements/form";
    }

    // 1.6 : enregistrement → POST /evenements
    @PostMapping
    public String enregistrer(@ModelAttribute("evenement") Evenement evenement, RedirectAttributes ra) {
        evenementService.enregistrer(evenement);
        ra.addFlashAttribute("succes", "Événement \"" + evenement.getNom() + "\" ajouté.");
        return "redirect:/evenements";
    }

    // Suppression (facultatif) : supprime aussi ses inscriptions (voir EvenementService)
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        evenementService.supprimer(id);
        ra.addFlashAttribute("succes", "Événement supprimé.");
        return "redirect:/evenements";
    }

    // Prépare la vue commune (liste + ids des événements où le participant connecté est déjà inscrit)
    private String afficher(List<Evenement> evenements, String titre, Participant participantConnecte, Model model) {
        Set<Long> idsInscrits = (participantConnecte == null)
                ? Set.of()
                : inscriptionService.idsEvenementsInscrits(participantConnecte.getId());
        model.addAttribute("evenements", evenements);
        model.addAttribute("titre", titre);
        model.addAttribute("idsInscrits", idsInscrits);
        return "evenements/liste";
    }
}

/*
 * =====================================================================================
 * IDÉES DES AUTRES SUJETS POUR LES CONTRÔLEURS DE "LISTE"
 * =====================================================================================
 *
 * 1) Liste + recherche à critères optionnels (Événements 2024 Q2.8) — formulaire en GET :
 *      @GetMapping
 *      public String liste(@RequestParam(required = false) String nom,
 *                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
 *                          Model model) {
 *          model.addAttribute("events", eventService.rechercher(nom, date));
 *          model.addAttribute("rechercheNom", nom);       // pré-remplir le formulaire
 *          model.addAttribute("rechercheDate", date);
 *          return "events/liste";
 *      }
 *
 * 2) Données pour TOUTES les vues du contrôleur (listes déroulantes, valeur de config) :
 *      @ModelAttribute("environnements") public Environnement[] environnements() { return Environnement.values(); }
 *      Bonus date limite (Événements 2024) :
 *      @ModelAttribute
 *      public void infosCommunes(Model model) {
 *          LocalDate today = LocalDate.now();
 *          model.addAttribute("today", today);
 *          model.addAttribute("registrationDeadline", registrationDeadline);   // lu avec @Value en String puis LocalDate.parse
 *          model.addAttribute("inscriptionsOuvertes", today.isBefore(registrationDeadline));
 *      }
 *      Bonus ancienneté (Accès serveurs) : model.addAttribute("minAnciennete", minAnciennete);  // @Value("${serveur.mise.en.service.min}")
 *
 * 3) Statistiques affichées sous la liste (Accès serveurs Q2.4) :
 *      model.addAttribute("moyennes", demandeService.moyenneDemandesParServeurParEnvironnement());   // Map → th:each="m : ${moyennes}"
 *
 * 4) Action déclenchée depuis une ligne de la liste :
 *      - Bibliothèque "Emprunter"           : POST /livres/{id}/emprunter → service.emprunter(id) ; catch → flash "erreur"
 *      - Accès serveurs "Demander un accès"  : GET /demandes/nouvelle?serveurId=5 → formulaire avec champ caché serveurId
 *      - Ici "S'inscrire"                    : POST /inscriptions/inscrire (evenementId) → voir InscriptionController
 *
 * 5) Modifier avec le même formulaire que l'ajout :
 *      @GetMapping("/{id}/modifier") → model.addAttribute("evenement", service.trouver(id)) → "evenements/form"
 *      + <input type="hidden" th:field="*{id}"> dans le formulaire : id vide → INSERT, id rempli → UPDATE.
 */
