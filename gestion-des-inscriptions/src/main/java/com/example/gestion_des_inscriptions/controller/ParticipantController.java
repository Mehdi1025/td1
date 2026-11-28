package com.example.gestion_des_inscriptions.controller;

import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.service.ParticipantService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * QUESTION 1.5 / 1.6 : contrôleur MVC des participants (liste + ajout)
 * QUESTION 1.9       : "se connecter" en tant que participant (session)
 * QUESTION 1.12      : "se déconnecter"
 *
 * Le contrôleur reçoit le SERVICE (jamais le repository) par injection de dépendances.
 */
@Controller
@RequestMapping("/participants")
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    // 1.6 : liste → GET /participants
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("participants", participantService.listerTous());
        return "participants/liste";                       // templates/participants/liste.html
    }

    // 1.6 : formulaire d'ajout → GET /participants/nouveau
    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("participant", new Participant());   // objet VIDE pour th:object
        return "participants/form";
    }

    // 1.6 : enregistrement → POST /participants
    // @ModelAttribute : Spring crée un Participant et appelle setNom, setPrenom... avec les champs du formulaire
    @PostMapping
    public String enregistrer(@ModelAttribute("participant") Participant participant,
                              Model model, RedirectAttributes ra) {
        try {
            participantService.enregistrer(participant);
            ra.addFlashAttribute("succes", "Participant " + participant.getPrenom() + " " + participant.getNom() + " ajouté.");
            return "redirect:/participants";               // PRG : évite le double envoi avec F5
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());  // ex. email déjà utilisé
            return "participants/form";                    // formulaire réaffiché, valeurs conservées
        }
    }

    // 1.9 : se connecter → POST /participants/3/connexion
    // @PathVariable : récupère le "3" du chemin de l'URL
    @PostMapping("/{id}/connexion")
    public String connexion(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Participant participant = participantService.trouver(id);
        session.setAttribute(SessionAdvice.PARTICIPANT_CONNECTE, participant);   // ← stocké en SESSION
        ra.addFlashAttribute("succes", "Connecté en tant que " + participant.getPrenom() + " " + participant.getNom() + ".");
        return "redirect:/evenements/disponibles";         // 1.10 : après connexion → événements disponibles
    }

    // 1.12 : se déconnecter → POST /participants/deconnexion
    @PostMapping("/deconnexion")
    public String deconnexion(HttpSession session, RedirectAttributes ra) {
        session.removeAttribute(SessionAdvice.PARTICIPANT_CONNECTE);   // (ou session.invalidate() : vide tout)
        ra.addFlashAttribute("succes", "Vous êtes déconnecté.");
        return "redirect:/participants";
    }

    // Suppression (facultatif) : supprime aussi ses inscriptions (voir ParticipantService)
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Participant connecte = (Participant) session.getAttribute(SessionAdvice.PARTICIPANT_CONNECTE);
        if (connecte != null && connecte.getId().equals(id)) {
            session.removeAttribute(SessionAdvice.PARTICIPANT_CONNECTE);
        }
        participantService.supprimer(id);
        ra.addFlashAttribute("succes", "Participant supprimé.");
        return "redirect:/participants";
    }
}

/*
 * =====================================================================================
 * SESSION : AUTRE CAS VU DANS LE SUJET "ACCÈS SERVEURS" (Q2.9)
 * "Stockez le dernier filtre de recherche dans la session pour le pré-remplir ; si aucun
 *  environnement n'est saisi, utilisez celui stocké en session."  → MÊME outil (HttpSession)
 * =====================================================================================
 *
 *  // objet stocké en session (PAS une entité) : public class FiltreServeur implements Serializable {
 *  //     private Environnement environnement; private StatutServeur statut; private String ip; + constructeurs + getters }
 *
 *  @GetMapping
 *  public String liste(@RequestParam(required = false) Environnement environnement,
 *                      @RequestParam(required = false) StatutServeur statut,
 *                      @RequestParam(required = false) String ip,
 *                      @RequestParam(required = false) String recherche,   // <input type="hidden" name="recherche" value="1">
 *                      HttpSession session, Model model) {
 *      FiltreServeur filtreSession = (FiltreServeur) session.getAttribute("filtreServeur");
 *      if (recherche == null && filtreSession != null) {            // retour sur la page → dernier filtre complet
 *          environnement = filtreSession.getEnvironnement(); statut = filtreSession.getStatut(); ip = filtreSession.getIp();
 *      } else if (environnement == null && filtreSession != null) { // recherche sans environnement → celui de la session
 *          environnement = filtreSession.getEnvironnement();
 *      }
 *      FiltreServeur filtre = new FiltreServeur(environnement, statut, ip);
 *      session.setAttribute("filtreServeur", filtre);              // mémorise le dernier filtre
 *      model.addAttribute("filtre", filtre);                        // pré-remplit le formulaire (th:selected / th:value)
 *      model.addAttribute("serveurs", serveurService.rechercher(environnement, statut, ip));
 *      return "serveurs/liste";
 *  }
 *  @GetMapping("/reinitialiser")
 *  public String reinitialiser(HttpSession session) { session.removeAttribute("filtreServeur"); return "redirect:/serveurs"; }
 *
 *  Méthodes HttpSession : setAttribute (stocker) · getAttribute (lire + cast, peut être null)
 *                         removeAttribute (effacer une clé) · invalidate (tout effacer)
 *
 * =====================================================================================
 * AFFICHER UNE ERREUR MÉTIER — LES 3 FAÇONS
 * =====================================================================================
 *  A. Réafficher le formulaire (valeurs conservées) : catch → model.addAttribute("erreur", msg) → return "xxx/form"
 *  B. Rediriger avec un message flash (action depuis une liste) : catch → ra.addFlashAttribute("erreur", msg) → "redirect:/xxx"
 *  C. Page d'erreur dédiée pour tout le contrôleur :
 *       @ExceptionHandler(RegleMetierException.class)
 *       public String gererErreur(RegleMetierException e, Model model) { model.addAttribute("erreur", e.getMessage()); return "erreur"; }
 *
 * =====================================================================================
 * ANNOTATIONS DE PARAMÈTRES
 * =====================================================================================
 *  @PathVariable Long id         → /participants/3/connexion          (morceau du chemin)
 *  @RequestParam Long serveurId  → /demandes/nouvelle?serveurId=3      (après le ?, ou champ de formulaire)
 *  @RequestParam(required = false) → paramètre optionnel (null si absent ; "" → null pour un enum/une date)
 *  @ModelAttribute Participant p → TOUS les champs du formulaire → un objet (via les setters)
 *  @RequestBody InscriptionRequest r → JSON du corps (API REST uniquement)
 *  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date → paramètre date "2026-12-15"
 */
