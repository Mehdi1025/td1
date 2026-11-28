package com.example.gestion_des_inscriptions.service;

import com.example.gestion_des_inscriptions.audit.AuditAction;
import com.example.gestion_des_inscriptions.dto.InscriptionRequest;
import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.exception.RessourceIntrouvableException;
import com.example.gestion_des_inscriptions.model.Evenement;
import com.example.gestion_des_inscriptions.model.Inscription;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.model.StatutInscription;
import com.example.gestion_des_inscriptions.repository.EvenementRepository;
import com.example.gestion_des_inscriptions.repository.InscriptionRepository;
import com.example.gestion_des_inscriptions.repository.ParticipantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * QUESTION 1.8 (+ 1.11, 1.13) : couche service de Inscription.
 *
 * POURQUOI UNE COUCHE SERVICE ? Toutes les règles sur les inscriptions sont ICI et nulle part ailleurs
 * (pas de double inscription, statut par défaut...). Les contrôleurs MVC (pages) ET REST (API)
 * appellent les mêmes méthodes : la règle est appliquée quel que soit le chemin, sans duplication.
 * Le service reçoit 3 repositories : il retrouve le participant et l'événement à partir des ids,
 * vérifie les règles, puis enregistre.
 */
@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final ParticipantRepository participantRepository;
    private final EvenementRepository evenementRepository;

    public InscriptionService(InscriptionRepository inscriptionRepository,
                              ParticipantRepository participantRepository,
                              EvenementRepository evenementRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.participantRepository = participantRepository;
        this.evenementRepository = evenementRepository;
    }

    // ---------------------------------------------------------------- READ

    public List<Inscription> listerToutes() {
        return inscriptionRepository.findAll();
    }

    public Inscription trouver(Long id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Inscription introuvable (id " + id + ")."));
    }

    public List<Inscription> listerParParticipant(Long participantId) {
        return inscriptionRepository.findByParticipantIdOrderByIdDesc(participantId);
    }

    // Ids des événements auxquels le participant est inscrit (hors annulées) → afficher "Déjà inscrit"
    public Set<Long> idsEvenementsInscrits(Long participantId) {
        return listerParParticipant(participantId).stream()
                .filter(i -> !i.isAnnulee())
                .map(i -> i.getEvenement().getId())
                .collect(Collectors.toSet());
    }

    /*
     * 1.13 : filtres OPTIONNELS (par événement, participant, statut) pour GET /api/v1/inscriptions.
     * Un critère null est ignoré. Filtre en Java : simple et toujours fiable.
     * (Variante SQL : voir en bas du fichier, requête @Query avec ":x IS NULL OR ...")
     */
    public List<Inscription> rechercher(Long participantId, Long evenementId, StatutInscription statut) {
        return inscriptionRepository.findAll().stream()
                .filter(i -> participantId == null || i.getParticipant().getId().equals(participantId))
                .filter(i -> evenementId == null || i.getEvenement().getId().equals(evenementId))
                .filter(i -> statut == null || i.getStatut() == statut)
                .toList();
    }

    // ---------------------------------------------------------------- CREATE

    /*
     * 1.11 : inscrire un participant à un événement.
     * Ordre : récupérer les objets → vérifier les règles (throw arrête tout) → compléter → save.
     */
    @AuditAction("Inscription d'un participant")
    public Inscription inscrire(Long participantId, Long evenementId, StatutInscription statut) {
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Participant introuvable (id " + participantId + ")."));
        Evenement evenement = evenementRepository.findById(evenementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Événement introuvable (id " + evenementId + ")."));

        // Règle 1.11 : le participant ne doit pas être déjà inscrit (une inscription annulée ne compte pas)
        if (inscriptionRepository.existsByParticipantIdAndEvenementIdAndStatutNot(
                participantId, evenementId, StatutInscription.ANNULEE)) {
            throw new RegleMetierException(participant.getPrenom() + " " + participant.getNom()
                    + " est déjà inscrit(e) à l'événement \"" + evenement.getNom() + "\".");
        }

        StatutInscription statutFinal = (statut != null) ? statut : StatutInscription.CONFIRMEE;
        return inscriptionRepository.save(new Inscription(participant, evenement, statutFinal));   // INSERT
    }

    // 1.13 : création depuis l'API REST (le corps JSON contient les ids)
    public Inscription creer(InscriptionRequest requete) {
        verifierRequete(requete);
        return inscrire(requete.participantId(), requete.evenementId(), requete.statut());
    }

    // ---------------------------------------------------------------- UPDATE

    // 1.13 : PUT /api/v1/inscriptions/{id} — mise à jour complète
    public Inscription mettreAJour(Long id, InscriptionRequest requete) {
        verifierRequete(requete);
        Inscription inscription = trouver(id);

        Participant participant = participantRepository.findById(requete.participantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Participant introuvable (id " + requete.participantId() + ")."));
        Evenement evenement = evenementRepository.findById(requete.evenementId())
                .orElseThrow(() -> new RessourceIntrouvableException("Événement introuvable (id " + requete.evenementId() + ")."));

        // Même règle de doublon, en excluant l'inscription qu'on modifie
        if (inscriptionRepository.existsByParticipantIdAndEvenementIdAndStatutNotAndIdNot(
                participant.getId(), evenement.getId(), StatutInscription.ANNULEE, id)) {
            throw new RegleMetierException("Ce participant a déjà une autre inscription à cet événement.");
        }

        inscription.setParticipant(participant);
        inscription.setEvenement(evenement);
        if (requete.statut() != null) {
            inscription.setStatut(requete.statut());
        }
        return inscriptionRepository.save(inscription);   // id rempli → UPDATE
    }

    // Changer seulement le statut (menu déroulant de la page des inscriptions)
    public Inscription modifierStatut(Long id, StatutInscription statut) {
        Inscription inscription = trouver(id);
        inscription.setStatut(statut);
        return inscriptionRepository.save(inscription);
    }

    // "Annuler" = on garde l'historique avec le statut ANNULEE (≠ supprimer)
    @AuditAction("Annulation d'une inscription")
    public void annuler(Long id) {
        Inscription inscription = trouver(id);
        if (inscription.isAnnulee()) {
            throw new RegleMetierException("Cette inscription est déjà annulée.");
        }
        inscription.setStatut(StatutInscription.ANNULEE);
        inscriptionRepository.save(inscription);
    }

    // Annulation par le participant connecté : il ne peut annuler QUE ses propres inscriptions
    public void annulerPourParticipant(Long inscriptionId, Long participantId) {
        Inscription inscription = trouver(inscriptionId);
        if (!inscription.getParticipant().getId().equals(participantId)) {
            throw new RegleMetierException("Vous ne pouvez annuler que vos propres inscriptions.");
        }
        annuler(inscriptionId);
    }

    // ---------------------------------------------------------------- DELETE

    @AuditAction("Suppression d'une inscription")
    public void supprimer(Long id) {
        trouver(id);                                  // erreur claire si l'id n'existe pas
        inscriptionRepository.deleteById(id);
    }

    private void verifierRequete(InscriptionRequest requete) {
        if (requete == null || requete.participantId() == null || requete.evenementId() == null) {
            throw new RegleMetierException("participantId et evenementId sont obligatoires.");
        }
    }
}

/*
 * =====================================================================================
 * RÈGLES MÉTIER VUES DANS LES AUTRES SUJETS (même principe : vérifier dans le SERVICE puis throw)
 * =====================================================================================
 *
 * R1 — Seuil max configurable (Événements 2024 Q2.9 : max 100 participants, à l'ajout ET à la modif)
 *     private final int capaciteMax;
 *     public EventService(EventRepository repo, @Value("${evenement.capacite.max:100}") int capaciteMax) {...}
 *     public Event enregistrer(Event e) {
 *         if (e.getNombreParticipants() != null && e.getNombreParticipants() > capaciteMax)
 *             throw new RegleMetierException("Nombre de participants supérieur à la capacité (" + capaciteMax + ").");
 *         return repo.save(e);        // ajout ET modification passent ici → règle appliquée aux deux
 *     }
 *     (import : org.springframework.beans.factory.annotation.Value — PAS celui de Lombok)
 *
 * R2 — Statut interdit (Accès serveurs : pas de demande sur un serveur Hors ligne / Maintenance)
 *     if (serveur.getStatut() != StatutServeur.ACTIF) throw new RegleMetierException("Serveur indisponible.");
 *
 * R3 — Doublon (Accès serveurs : accès déjà actif ; ici : déjà inscrit)
 *     if (demandeRepo.existsByEmailIgnoreCaseAndServeurIdAndStatut(email, serveurId, StatutDemande.APPROUVEE))
 *         throw new RegleMetierException("Accès déjà actif.");
 *
 * R4 — Quota (Accès serveurs : ADMIN seulement si nb admins actifs < acces.admin.max)
 *     long admins = demandeRepo.countByServeurIdAndNiveauAccesAndStatut(id, NiveauAcces.ADMIN, StatutDemande.APPROUVEE);
 *     if (admins >= adminMax) throw new RegleMetierException("Quota ADMIN atteint.");   // "< max" autorisé → refus si >= max
 *
 * R5 — Stock / disponibilité (Bibliothèque Q3.2-3.3 : bouton "Emprunter", message si indisponible)
 *     @Transactional
 *     public Emprunt emprunter(Long livreId) {
 *         Livre livre = livreRepository.findById(livreId).orElseThrow(...);
 *         if (livre.getNombreExemplaires() == null || livre.getNombreExemplaires() <= 0)
 *             throw new RegleMetierException("Le livre \"" + livre.getTitre() + "\" n'est pas disponible.");
 *         livre.setNombreExemplaires(livre.getNombreExemplaires() - 1);    // on DIMINUE le stock
 *         livreRepository.save(livre);
 *         Emprunt emprunt = new Emprunt();
 *         emprunt.setLivre(livre);
 *         emprunt.setDateEmprunt(LocalDate.now());
 *         emprunt.setStatut(StatutEmprunt.EN_COURS);
 *         return empruntRepository.save(emprunt);   // @Transactional : stock ET emprunt, ou rien
 *     }
 *     Rendre un livre : statut TERMINE + nombreExemplaires + 1 (même @Transactional).
 *
 * R6 — Statistique groupée (Accès serveurs : moyenne de demandes par serveur, par environnement)
 *     public Map<Environnement, Double> moyenneParEnvironnement() {
 *         Map<Environnement, Double> res = new LinkedHashMap<>();          // garde l'ordre DEV, STAGING, PROD
 *         for (Environnement env : Environnement.values()) {
 *             long nbServeurs = serveurRepo.countByEnvironnement(env);
 *             long nbDemandes = demandeRepo.countByServeurEnvironnement(env);
 *             res.put(env, nbServeurs == 0 ? 0.0 : (double) nbDemandes / nbServeurs);   // cast : pas de division entière
 *         }
 *         return res;
 *     }
 *     Moyenne en ignorant les valeurs non renseignées (exercice JDBC) :
 *         liste.stream().map(Utilisateur::getTentativesEchouees).filter(Objects::nonNull)
 *              .mapToInt(Integer::intValue).average().orElse(0.0);
 *
 * R7 — Recherche multi-critère (Événements Q2.8, Accès serveurs Q2.8) : critère null OU vide → ignoré
 *     Méthode A (requête) : @Query("... WHERE (:x IS NULL OR s.x = :x) ...") + transformer "" en null :
 *         String ipFiltre = (ip == null || ip.isBlank()) ? null : ip.trim();
 *     Méthode B (if + query methods, sûr pour 2 critères) :
 *         boolean nomVide = (nom == null || nom.isBlank());
 *         if (nomVide && date == null) return repo.findAll();
 *         if (date == null) return repo.findByNomContainingIgnoreCase(nom.trim());
 *         if (nomVide) return repo.findByDateEvenement(date);
 *         return repo.findByNomContainingIgnoreCaseAndDateEvenement(nom.trim(), date);
 *     Méthode C (stream, comme rechercher() ci-dessus) :
 *         repo.findAll().stream().filter(s -> env == null || s.getEnvironnement() == env)...toList();
 *
 * R8 — Suppression avec dépendances : @Transactional + supprimer les enfants avant le parent
 *     (voir ParticipantService.supprimer / EvenementService.supprimer)
 *
 * R9 — Valeur de date configurable (Événements bonus / exercice JDBC Q1.2) :
 *     @Value("${utilisateur.password.duree.max}") int dureeMax;
 *     LocalDate dateLimite = LocalDate.now().minusDays(dureeMax);       // "plus de N jours" = "avant (aujourd'hui - N)"
 *     return dao.findActifsAvecMotDePasseModifieAvant(dateLimite);
 *
 * R10 — Approbation (Accès serveurs) : l'accès est "accordé" à l'approbation → on REVÉRIFIE
 *     les règles (doublon, quota) dans approuver(id), et on refuse si la demande n'est plus EN_ATTENTE.
 */
