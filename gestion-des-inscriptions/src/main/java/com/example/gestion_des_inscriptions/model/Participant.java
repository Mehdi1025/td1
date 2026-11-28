package com.example.gestion_des_inscriptions.model;

import jakarta.persistence.*;

/*
 * QUESTION 1.2 : entité Participant (id, nom, prénom, email, téléphone).
 * @Entity → table "participant" ; JPA exige : @Id + constructeur vide + getters/setters.
 */
@Entity
@Table(name = "participant")
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // clé primaire auto-incrémentée
    private Long id;                                      // Long (et pas long) : null = pas encore en base

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)              // un email = un participant (sert à la "connexion")
    private String email;

    @Column(nullable = false)
    private String telephone;

    public Participant() {
    }

    public Participant(String nom, String prenom, String email, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
}

/*
 * =====================================================================================
 * IDÉES DES AUTRES SUJETS SUR LES MODÈLES "PERSONNE / UTILISATEUR"
 * =====================================================================================
 *
 * 1) Noms des getters/setters : ils DOIVENT suivre l'attribut (getPrenom pour "prenom",
 *    getTelephone pour "telephone"). Thymeleaf (${p.prenom}) et le formulaire (th:field="*{prenom}")
 *    les trouvent PAR LEUR NOM. "getPrennom" ou "gettelephone" → erreur 500 / champ jamais rempli.
 *    → Toujours générer avec IntelliJ : Alt + Insert → Getter and Setter → Ctrl+A.
 *
 * 2) Exercice "maintenance" JDBC (Utilisateur) : la classe n'est PAS une @Entity (pas de JPA),
 *    c'est le DAO qui la remplit à la main avec rs.getString(...).
 *    Piège : un champ "int tentativesEchouees" vaut 0 quand la colonne est NULL → moyenne fausse.
 *    Utiliser Integer (peut être null) :
 *        private Boolean actif;
 *        private LocalDate dateModificationMdp;     // mot de passe modifié le...
 *        private LocalDateTime derniereConnexion;   // tri par dernière connexion
 *        private Integer tentativesEchouees;        // null = "non renseigné"
 *
 * 3) Validation automatique (si on ajoute spring-boot-starter-validation) :
 *        @NotBlank private String nom;
 *        @Email @NotBlank private String email;
 *        @Pattern(regexp = "0[1-9][0-9]{8}") private String telephone;
 *    + dans le contrôleur : enregistrer(@Valid @ModelAttribute Participant p, BindingResult result)
 *      if (result.hasErrors()) return "participants/form";
 *    + dans la vue : <span th:errors="*{email}"></span>
 *
 * 4) Lombok à la place des getters/setters :
 *        @Entity @Getter @Setter @NoArgsConstructor public class Participant { ... }
 *    (ne PAS mettre @Data sur une entité : equals/hashCode/toString posent problème avec les relations)
 *
 * 5) Constructeur avec paramètres : on n'y met pas l'id (il est généré par la base).
 *
 * 6) Si le sujet parle de "demandeur" avec juste un nom + email (Accès serveurs : DemandeAcces),
 *    on ne crée PAS d'entité Personne : nom et email sont de simples colonnes de la demande,
 *    et l'email sert d'identifiant pour la règle "doublon".
 */
