package com.example.maintenance.employes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/*
 * Classe de données du cas JDBC (Employés 2024 ; même principe pour Utilisateurs 2026).
 * PAS d'@Entity : il n'y a pas de JPA ici, c'est le DAO qui remplit l'objet à partir des lignes SQL.
 *
 * ⚠️ Piège classique à commenter : "int performance" vaut 0 quand la colonne est NULL
 *    → la moyenne devient fausse. On utilise Integer (peut être null).
 */
public class Employe {

    private Long id;
    private String nom;
    private String poste;
    private LocalDate dateEmbauche;
    private Integer performance;            // null = non renseignée
    private Boolean actif;
    private LocalDateTime derniereConnexion;

    public Employe() {
    }

    // Champ calculé (non stocké) : nombre d'années depuis l'embauche
    public long getAncienneteAnnees() {
        return dateEmbauche == null ? 0 : ChronoUnit.YEARS.between(dateEmbauche, LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    public LocalDate getDateEmbauche() { return dateEmbauche; }
    public void setDateEmbauche(LocalDate dateEmbauche) { this.dateEmbauche = dateEmbauche; }
    public Integer getPerformance() { return performance; }
    public void setPerformance(Integer performance) { this.performance = performance; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime derniereConnexion) { this.derniereConnexion = derniereConnexion; }
}
