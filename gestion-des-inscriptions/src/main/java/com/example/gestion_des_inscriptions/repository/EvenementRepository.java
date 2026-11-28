package com.example.gestion_des_inscriptions.repository;

import com.example.gestion_des_inscriptions.model.Evenement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/*
 * QUESTION 1.3 : repository Spring Data JPA pour Evenement (CRUD hérité de JpaRepository).
 * + requêtes utilisées par 1.10 / 1.14 (événements à venir, entre deux dates).
 */
public interface EvenementRepository extends JpaRepository<Evenement, Long> {

    // Tous les événements, triés par date
    List<Evenement> findAllByOrderByDateAsc();

    // 1.10 / 1.14 : événements à venir → WHERE date_evenement >= ? ORDER BY date_evenement
    List<Evenement> findByDateGreaterThanEqualOrderByDateAsc(LocalDate debut);

    // 1.14 : événements entre deux dates (bornes incluses) → WHERE date_evenement BETWEEN ? AND ?
    List<Evenement> findByDateBetweenOrderByDateAsc(LocalDate debut, LocalDate fin);
}

/*
 * =====================================================================================
 * CATALOGUE DE "QUERY METHODS" VUES DANS LES AUTRES SUJETS (Spring écrit le SQL à partir du nom)
 * Les paramètres suivent l'ORDRE du nom. Mots-clés : And, Or, Containing, IgnoreCase, Between,
 * After, Before, GreaterThan, LessThan, IsNull, Not, In, OrderBy...Asc/Desc.
 * "ServeurId" = serveur.id : Spring SUIT la relation.
 * =====================================================================================
 *
 * Événements 2024 (Q2.8 recherche par nom et date, critères optionnels) :
 *     List<Event> findByNomContainingIgnoreCase(String nom);                       // LIKE %nom%
 *     List<Event> findByDateEvenement(LocalDate date);
 *     List<Event> findByNomContainingIgnoreCaseAndDateEvenement(String nom, LocalDate date);
 *
 * Bibliothèque (Q4.2 livres disponibles = au moins 1 exemplaire) :
 *     List<Livre> findByNombreExemplairesGreaterThan(Integer min);                 // appel : (0)
 *     List<Livre> findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(String t, String a);
 *
 * Accès serveurs (Q2.4 moyenne, quota, doublon ; Q2.6 suppression) :
 *     long countByEnvironnement(Environnement env);                                // ServeurRepository
 *     long countByServeurEnvironnement(Environnement env);                         // à travers la relation
 *     long countByServeurIdAndNiveauAccesAndStatut(Long serveurId, NiveauAcces n, StatutDemande s);
 *     boolean existsByEmailIgnoreCaseAndServeurIdAndStatut(String email, Long serveurId, StatutDemande s);
 *     boolean existsByAdresseIp(String ip);
 *     void deleteByServeurId(Long serveurId);                                      // appelée dans un @Transactional
 *     List<DemandeAcces> findAllByOrderByDateDemandeDescIdDesc();
 *
 * Accès serveurs (Q2.8 recherche multi-critère, critère null = ignoré) — requête écrite à la main (JPQL) :
 *     @Query("""
 *         SELECT s FROM Serveur s
 *         WHERE (:environnement IS NULL OR s.environnement = :environnement)
 *           AND (:statut IS NULL OR s.statut = :statut)
 *           AND (:ip IS NULL OR s.adresseIp LIKE CONCAT('%', :ip, '%'))
 *         ORDER BY s.nom
 *         """)
 *     List<Serveur> rechercher(@Param("environnement") Environnement env,
 *                              @Param("statut") StatutServeur statut,
 *                              @Param("ip") String ip);
 *     (JPQL = noms des CLASSES et ATTRIBUTS Java, pas des tables ; "" doit être transformé en null dans le service)
 *
 * Employés 2024 (ancienneté > N ans) :
 *     List<Employe> findByDateEmbaucheBefore(LocalDate date);      // appel : (LocalDate.now().minusYears(n))
 *
 * Exercice JDBC "utilisateurs" (pas de JPA → SQL à la main avec JdbcTemplate) :
 *     jdbcTemplate.query("SELECT * FROM utilisateurs WHERE actif = TRUE AND date_modification_mdp < ?", MAPPER, dateLimite);
 *     jdbcTemplate.query("SELECT * FROM utilisateurs WHERE actif = TRUE ORDER BY derniere_connexion DESC NULLS LAST", MAPPER);
 *     jdbcTemplate.queryForObject("SELECT AVG(CAST(tentatives_echouees AS DOUBLE)) FROM utilisateurs
 *                                  WHERE tentatives_echouees IS NOT NULL", Double.class);
 */
