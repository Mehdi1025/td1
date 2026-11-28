package com.example.maintenance.employes;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 * CAS "REMPLACER L'API JDBC CLASSIQUE PAR JdbcTemplate" (Employés 2024 Q1.5 / Utilisateurs 2026 Q1.5).
 * Comparer avec avant/EmployeDaoJdbcClassique.java.
 *
 * JdbcTemplate :
 *  - ouvre et ferme la connexion tout seul (plus de fuite) ;
 *  - utilise des requêtes paramétrées "?" (plus d'injection SQL) ;
 *  - transforme SQLException en DataAccessException (non vérifiée) : plus de try/catch ;
 *  - est créé par Spring Boot à partir de spring.datasource.* et injecté par constructeur.
 *
 *   query(sql, rowMapper, params...)          → plusieurs lignes  → List<T>
 *   queryForObject(sql, Type.class, params...) → UNE valeur (COUNT, AVG...)
 *   update(sql, params...)                     → INSERT / UPDATE / DELETE → nb de lignes modifiées
 */
@Repository
public class EmployeDao {

    private final JdbcTemplate jdbcTemplate;

    public EmployeDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // UNE ligne → UN objet (écrit une seule fois, réutilisé partout)
    private static final RowMapper<Employe> EMPLOYE_MAPPER = (rs, rowNum) -> {
        Employe e = new Employe();
        e.setId(rs.getLong("id"));
        e.setNom(rs.getString("nom"));
        e.setPoste(rs.getString("poste"));
        e.setDateEmbauche(rs.getObject("date_embauche", LocalDate.class));
        e.setPerformance(rs.getObject("performance", Integer.class));          // NULL reste null
        e.setActif(rs.getObject("actif", Boolean.class));
        e.setDerniereConnexion(rs.getObject("derniere_connexion", LocalDateTime.class));
        return e;
    };

    // ---------------------------------------------------------- opérations existantes (conservées)

    public List<Employe> findAll() {
        return jdbcTemplate.query("SELECT * FROM employees", EMPLOYE_MAPPER);
    }

    public Optional<Employe> findById(Long id) {
        // query + findFirst : pas d'exception si l'id n'existe pas (queryForObject en lèverait une)
        return jdbcTemplate.query("SELECT * FROM employees WHERE id = ?", EMPLOYE_MAPPER, id)
                .stream().findFirst();
    }

    public Optional<Employe> findByNom(String nom) {
        return jdbcTemplate.query("SELECT * FROM employees WHERE nom = ?", EMPLOYE_MAPPER, nom)
                .stream().findFirst();
    }

    public int insert(Employe e) {
        return jdbcTemplate.update(
                "INSERT INTO employees (nom, poste, date_embauche, performance, actif) VALUES (?, ?, ?, ?, ?)",
                e.getNom(), e.getPoste(), e.getDateEmbauche(), e.getPerformance(), e.getActif());
    }

    public int update(Employe e) {
        return jdbcTemplate.update(
                "UPDATE employees SET nom = ?, poste = ?, date_embauche = ?, performance = ?, actif = ? WHERE id = ?",
                e.getNom(), e.getPoste(), e.getDateEmbauche(), e.getPerformance(), e.getActif(), e.getId());
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM employees WHERE id = ?", id);
    }

    // ---------------------------------------------------------- nouvelles fonctionnalités

    // Cas "ancienneté supérieure à N ans" : embauchés AVANT (aujourd'hui - N ans)
    public List<Employe> findEmbauchesAvant(LocalDate dateLimite) {
        return jdbcTemplate.query(
                "SELECT * FROM employees WHERE date_embauche < ? ORDER BY date_embauche",
                EMPLOYE_MAPPER, dateLimite);
    }

    // Cas "moyenne en ignorant les valeurs non renseignées" : AVG ignore déjà les NULL ;
    // CAST en DOUBLE pour éviter une moyenne entière ; renvoie null s'il n'y a aucune valeur.
    public Double performanceMoyenne() {
        return jdbcTemplate.queryForObject(
                "SELECT AVG(CAST(performance AS DOUBLE)) FROM employees WHERE performance IS NOT NULL",
                Double.class);
    }

    // Cas "trier les actifs par dernière connexion décroissante" (jamais connectés à la fin)
    public List<Employe> findActifsParDerniereConnexionDesc() {
        return jdbcTemplate.query(
                "SELECT * FROM employees WHERE actif = TRUE ORDER BY derniere_connexion DESC NULLS LAST",
                EMPLOYE_MAPPER);
    }

    // Cas "actifs + date dépassant une durée configurable" (Utilisateurs 2026 Q1.2), même modèle :
    //   SELECT * FROM utilisateurs WHERE actif = TRUE AND date_modification_mdp < ?   (param : now - N jours)
    public List<Employe> findActifsEmbauchesAvant(LocalDate dateLimite) {
        return jdbcTemplate.query(
                "SELECT * FROM employees WHERE actif = TRUE AND date_embauche < ?",
                EMPLOYE_MAPPER, dateLimite);
    }

    public long count() {
        Long n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM employees", Long.class);
        return n == null ? 0 : n;
    }
}
