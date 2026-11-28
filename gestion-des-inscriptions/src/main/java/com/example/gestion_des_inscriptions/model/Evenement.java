package com.example.gestion_des_inscriptions.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/*
 * QUESTION 1.2 : entité Evenement (id, nom, lieu, date, prix).
 */
@Entity
@Table(name = "evenement")
public class Evenement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String lieu;

    // "date" est aussi un mot SQL : on garde "date" en Java (comme l'énoncé) mais on renomme la colonne.
    // @DateTimeFormat : le <input type="date"> envoie "2026-12-15" → converti en LocalDate.
    @Column(name = "date_evenement", nullable = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @Column(nullable = false)
    private Double prix;

    public Evenement() {
    }

    public Evenement(String nom, String lieu, LocalDate date, Double prix) {
        this.nom = nom;
        this.lieu = lieu;
        this.date = date;
        this.prix = prix;
    }

    // Champ CALCULÉ (pas une colonne) : l'événement est-il à venir ? → vue : ${e.disponible}
    @Transient
    public boolean isDisponible() {
        return date != null && !date.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }
}

/*
 * =====================================================================================
 * IDÉES DES AUTRES SUJETS SUR LES MODÈLES "OBJET MÉTIER" (événement, serveur, livre...)
 * =====================================================================================
 *
 * 1) Choisir le bon type Java :
 *      texte court (nom, lieu, OS, titre, auteur) .... String  + @Column(nullable = false)
 *      texte long (description) ...................... String  + @Column(length = 1000)   (défaut 255)
 *      date (jour) ................................... LocalDate     + @DateTimeFormat(iso = ISO.DATE)
 *      date + heure .................................. LocalDateTime + @DateTimeFormat(iso = ISO.DATE_TIME)
 *      nombre entier (participants, exemplaires) ..... Integer (pas int : peut être null)
 *      prix / montant ................................ Double (simple) ou BigDecimal (calcul exact)
 *      oui/non ....................................... Boolean
 *      liste fermée (statut, environnement) .......... enum + @Enumerated(EnumType.STRING)
 *      adresse IP .................................... String + @Column(unique = true, length = 45)
 *
 * 2) Événements 24/10/2024 (entité "Event") : nom, date, lieu, description, nombre de participants
 *        @Table(name = "events")                    // "event" seul peut être un mot réservé
 *        @Column(length = 1000) private String description;
 *        @Column(nullable = false) private Integer nombreParticipants;   // règle "capacité max 100" dans le SERVICE
 *        private LocalDate dateEvenement;           // éviter un attribut nommé "date" quand c'est possible
 *
 * 3) Accès serveurs (entité "Serveur") : nom, adresse IP, environnement, OS, statut, date de mise en service
 *        @Enumerated(EnumType.STRING) @Column(nullable = false) private Environnement environnement; // DEV/STAGING/PROD
 *        @Enumerated(EnumType.STRING) @Column(nullable = false) private StatutServeur statut;        // + libellé
 *        @Column(nullable = false, unique = true, length = 45) private String adresseIp;
 *        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate dateMiseEnService;
 *
 *    Bonus "ancienneté" : champ calculé, PAS stocké en base → @Transient
 *        @Transient
 *        public long getAncienneteJours() {
 *            if (dateMiseEnService == null) return 0;
 *            return java.time.temporal.ChronoUnit.DAYS.between(dateMiseEnService, LocalDate.now());
 *        }
 *        → vue : th:class="${s.ancienneteJours < minAnciennete ? 'rouge' : ''}"
 *
 * 4) Bibliothèque 11/10/2024 (entité "Livre") : titre, auteur, nombreExemplaires
 *        @Column(nullable = false) private String titre;
 *        @Column(nullable = false) private String auteur;
 *        @Column(nullable = false) private Integer nombreExemplaires;   // = STOCK disponible
 *        @Transient public boolean isDisponible() { return nombreExemplaires != null && nombreExemplaires > 0; }
 *    Le stock est DIMINUÉ par le service lors d'un emprunt (jamais directement par le contrôleur).
 *
 * 5) Champ "booléen calculé" → le getter commence par "is" : isDisponible() → ${e.disponible}
 *    (même idée : isEnAttente() sur une demande d'accès pour n'afficher Approuver/Rejeter que si besoin).
 *
 * 6) Événement à venir côté base : on ne stocke PAS "disponible" ; on le calcule (@Transient)
 *    ou on filtre dans le repository : findByDateGreaterThanEqualOrderByDateAsc(LocalDate.now()).
 */
