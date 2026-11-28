package com.example.gestion_des_inscriptions.model;

import jakarta.persistence.*;

/*
 * QUESTION 1.7 : entité Inscription (id, participantId → Participant, evenementId → Evenement, statut).
 *
 * "participantId / evenementId (clé étrangère)" → @ManyToOne + @JoinColumn(name = "participant_id")
 *   - en BASE : colonnes participant_id et evenement_id = clés étrangères (FOREIGN KEY)
 *   - en JAVA : on manipule directement les objets (i.getParticipant().getNom())
 *
 * @ManyToOne se lit DEPUIS la classe où il est écrit :
 *   "plusieurs INSCRIPTIONS → un participant" (un participant peut donc avoir plusieurs inscriptions)
 *   "plusieurs INSCRIPTIONS → un événement"   (un événement peut avoir plusieurs inscrits)
 * ⚠️ @OneToOne serait FAUX : il ajoute une contrainte UNIQUE → une seule inscription par participant.
 * ⚠️ Chaque @JoinColumn a son PROPRE nom (pas "id" : c'est déjà la clé primaire).
 */
@Entity
@Table(name = "inscription")
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)                 // optional = false → NOT NULL
    @JoinColumn(name = "participant_id")
    private Participant participant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evenement_id")
    private Evenement evenement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutInscription statut;

    public Inscription() {
    }

    public Inscription(Participant participant, Evenement evenement, StatutInscription statut) {
        this.participant = participant;
        this.evenement = evenement;
        this.statut = statut;
    }

    // Champ calculé pour la vue : ${i.annulee}
    @Transient
    public boolean isAnnulee() {
        return statut == StatutInscription.ANNULEE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Participant getParticipant() { return participant; }
    public void setParticipant(Participant participant) { this.participant = participant; }

    public Evenement getEvenement() { return evenement; }
    public void setEvenement(Evenement evenement) { this.evenement = evenement; }

    public StatutInscription getStatut() { return statut; }
    public void setStatut(StatutInscription statut) { this.statut = statut; }
}

/*
 * =====================================================================================
 * IDÉES DES AUTRES SUJETS SUR LES RELATIONS ENTRE ENTITÉS
 * =====================================================================================
 *
 * 1) Bibliothèque 11/10/2024 — Emprunt (id, livreId → Livre, dateEmprunt, statut) : même schéma
 *        @ManyToOne(optional = false)
 *        @JoinColumn(name = "livre_id")
 *        private Livre livre;
 *        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate dateEmprunt;   // remplie par le service : LocalDate.now()
 *        @Enumerated(EnumType.STRING) @Column(nullable = false) private StatutEmprunt statut; // EN_COURS / TERMINE
 *
 * 2) Accès serveurs — DemandeAcces (nom du demandeur, email, serveur cible, niveau, date, statut) :
 *        @ManyToOne(optional = false) @JoinColumn(name = "serveur_id") private Serveur serveur;
 *        private String nomDemandeur;  private String email;     // pas d'entité "Utilisateur"
 *        @Enumerated(EnumType.STRING) private NiveauAcces niveauAcces;
 *        private LocalDate dateDemande;                         // remplie par le service
 *        @Enumerated(EnumType.STRING) private StatutDemande statut;   // EN_ATTENTE à la création
 *        @Transient public boolean isEnAttente() { return statut == StatutDemande.EN_ATTENTE; }
 *
 * 3) Option B : "entités indépendantes" / stocker juste l'id (sans relation JPA) :
 *        @Column(nullable = false) private Long participantId;
 *    → pas de clé étrangère, il faut relire l'objet avec participantRepository.findById(participantId).
 *    Option A (@ManyToOne) est préférable dès qu'on veut naviguer (i.participant.nom) ou faire
 *    des requêtes "à travers" la relation (countByServeurEnvironnement...).
 *
 * 4) Les 4 relations :
 *      @OneToOne   un ↔ un (FK UNIQUE)            ex. Participant ↔ Badge
 *          @OneToOne @JoinColumn(name = "participant_id") private Participant participant;
 *          (côté inverse facultatif : @OneToOne(mappedBy = "participant") private Badge badge;)
 *      @ManyToOne  plusieurs → un (le plus fréquent) ex. Inscription → Participant
 *      @OneToMany  un → plusieurs (côté inverse, facultatif)
 *          @OneToMany(mappedBy = "participant") private List<Inscription> inscriptions;
 *      @ManyToMany plusieurs ↔ plusieurs (table de jointure, AUCUN attribut en plus)
 *          @ManyToMany @JoinTable(name = "participant_evenement",
 *              joinColumns = @JoinColumn(name = "participant_id"),
 *              inverseJoinColumns = @JoinColumn(name = "evenement_id"))
 *          private List<Evenement> evenements;
 *    → Ici une ENTITÉ Inscription (2 x @ManyToOne) plutôt qu'un @ManyToMany car l'inscription
 *      a sa propre donnée (le statut). Dès qu'il y a un attribut en plus : entité intermédiaire.
 *
 * 5) Supprimer un parent (participant, serveur, livre) qui a des enfants → erreur de clé étrangère.
 *    Solution dans le SERVICE : @Transactional + supprimer d'abord les enfants
 *    (inscriptionRepository.deleteByParticipantId(id) puis participantRepository.deleteById(id)).
 */
