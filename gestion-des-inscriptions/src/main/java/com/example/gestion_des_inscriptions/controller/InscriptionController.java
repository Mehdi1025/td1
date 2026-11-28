package com.example.gestion_des_inscriptions.controller;

import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.model.StatutInscription;
import com.example.gestion_des_inscriptions.service.EvenementService;
import com.example.gestion_des_inscriptions.service.InscriptionService;
import com.example.gestion_des_inscriptions.service.ParticipantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * QUESTION 1.8  : contrôleur MVC de Inscription (liste, création, changement de statut, annulation, suppression)
 * QUESTION 1.11 : "S'inscrire" depuis la vue des événements (participant lu dans la SESSION)
 * + "Mes inscriptions" : le participant connecté consulte et annule ses inscriptions (objectif du sujet)
 *
 * @SessionAttribute(name = "...", required = false) Participant p
 *   = lit directement l'attribut de session (équivaut à (Participant) session.getAttribute("...")) ;
 *     null si personne n'est connecté. ⚠️ Ne pas utiliser @ModelAttribute pour ça : si la valeur est
 *     absente, Spring crée un Participant VIDE au lieu de null.
 */
@Controller
@RequestMapping("/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;
    private final ParticipantService participantService;
    private final EvenementService evenementService;

    public InscriptionController(InscriptionService inscriptionService,
                                 ParticipantService participantService,
                                 EvenementService evenementService) {
        this.inscriptionService = inscriptionService;
        this.participantService = participantService;
        this.evenementService = evenementService;
    }

    // Liste des statuts pour les <select> de toutes les vues de ce contrôleur
    @ModelAttribute("statuts")
    public StatutInscription[] statuts() {
        return StatutInscription.values();
    }

    // ------------------------------------------------------------ 1.8 : gestion (vue "administration")

    // GET /inscriptions
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("inscriptions", inscriptionService.listerToutes());
        return "inscriptions/liste";
    }

    // GET /inscriptions/nouvelle : formulaire (choix du participant, de l'événement, du statut)
    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        remplirFormulaire(model);
        return "inscriptions/form";
    }

    // POST /inscriptions
    // @RequestParam (et pas @ModelAttribute Inscription) : le formulaire envoie des IDS, l'entité contient
    // des OBJETS → c'est le service qui retrouve le participant et l'événement en base.
    @PostMapping
    public String creer(@RequestParam Long participantId,
                        @RequestParam Long evenementId,
                        @RequestParam(required = false) StatutInscription statut,
                        Model model, RedirectAttributes ra) {
        try {
            inscriptionService.inscrire(participantId, evenementId, statut);
            ra.addFlashAttribute("succes", "Inscription créée.");
            return "redirect:/inscriptions";
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            remplirFormulaire(model);
            return "inscriptions/form";
        }
    }

    // POST /inscriptions/3/statut : modifier le statut
    @PostMapping("/{id}/statut")
    public String modifierStatut(@PathVariable Long id, @RequestParam StatutInscription statut, RedirectAttributes ra) {
        inscriptionService.modifierStatut(id, statut);
        ra.addFlashAttribute("succes", "Statut modifié.");
        return "redirect:/inscriptions";
    }

    // POST /inscriptions/3/annuler
    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inscriptionService.annuler(id);
            ra.addFlashAttribute("succes", "Inscription annulée.");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/inscriptions";
    }

    // POST /inscriptions/3/supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        inscriptionService.supprimer(id);
        ra.addFlashAttribute("succes", "Inscription supprimée.");
        return "redirect:/inscriptions";
    }

    // ------------------------------------------------------------ 1.11 : "S'inscrire" (participant connecté)

    // POST /inscriptions/inscrire  (bouton dans la vue des événements, champ caché evenementId)
    @PostMapping("/inscrire")
    public String inscrire(@RequestParam Long evenementId,
                           @SessionAttribute(name = SessionAdvice.PARTICIPANT_CONNECTE, required = false) Participant participantConnecte,
                           RedirectAttributes ra) {
        if (participantConnecte == null) {                                  // pas connecté → page des participants
            ra.addFlashAttribute("erreur", "Connectez-vous d'abord en tant que participant.");
            return "redirect:/participants";
        }
        try {
            inscriptionService.inscrire(participantConnecte.getId(), evenementId, StatutInscription.CONFIRMEE);
            ra.addFlashAttribute("succes", "Inscription confirmée !");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());                 // ex. "déjà inscrit(e)"
        }
        return "redirect:/evenements/disponibles";
    }

    // ------------------------------------------------------------ "Mes inscriptions" (consulter / annuler)

    // GET /inscriptions/mes-inscriptions
    @GetMapping("/mes-inscriptions")
    public String mesInscriptions(@SessionAttribute(name = SessionAdvice.PARTICIPANT_CONNECTE, required = false) Participant participantConnecte,
                                  Model model, RedirectAttributes ra) {
        if (participantConnecte == null) {
            ra.addFlashAttribute("erreur", "Connectez-vous d'abord en tant que participant.");
            return "redirect:/participants";
        }
        model.addAttribute("inscriptions", inscriptionService.listerParParticipant(participantConnecte.getId()));
        return "inscriptions/mes-inscriptions";
    }

    // POST /inscriptions/mes-inscriptions/3/annuler
    @PostMapping("/mes-inscriptions/{id}/annuler")
    public String annulerMonInscription(@PathVariable Long id,
                                        @SessionAttribute(name = SessionAdvice.PARTICIPANT_CONNECTE, required = false) Participant participantConnecte,
                                        RedirectAttributes ra) {
        if (participantConnecte == null) {
            return "redirect:/participants";
        }
        try {
            inscriptionService.annulerPourParticipant(id, participantConnecte.getId());
            ra.addFlashAttribute("succes", "Inscription annulée.");
        } catch (RegleMetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/inscriptions/mes-inscriptions";
    }

    private void remplirFormulaire(Model model) {
        model.addAttribute("participants", participantService.listerTous());
        model.addAttribute("evenements", evenementService.listerTous());
    }
}
