package com.example.maintenance.employes.avant;

import com.example.maintenance.employes.Employe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * ⚠️ CODE "AVANT" — EXEMPLE DE CE QU'ON TROUVE DANS LE DÉPÔT À MAINTENIR (question "commentez les problèmes").
 * Cette classe n'est volontairement PAS un bean Spring (pas de @Repository) : elle ne sert qu'à montrer
 * les erreurs typiques et LA FAÇON DE LES COMMENTER. La version corrigée est employes/EmployeDao.java.
 */
public class EmployeDaoJdbcClassique {

    // PROBLÈME : URL et identifiants de la base en dur dans le code → à mettre dans application.properties
    private static final String URL = "jdbc:h2:mem:maintenance";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public List<Employe> findAll() {
        List<Employe> employes = new ArrayList<>();
        try {
            // PROBLÈME : Connection / Statement / ResultSet jamais fermés → fuite de connexions
            //            (utiliser try-with-resources, ou JdbcTemplate qui ferme tout seul)
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery("SELECT * FROM employees");
            while (rs.next()) {
                Employe e = new Employe();
                e.setId(rs.getLong("id"));
                e.setNom(rs.getString("nom"));
                e.setPoste(rs.getString("poste"));
                e.setDateEmbauche(rs.getDate("date_embauche").toLocalDate());
                // PROBLÈME : rs.getInt() renvoie 0 quand la colonne est NULL → moyenne faussée
                //            → rs.getObject("performance", Integer.class)
                e.setPerformance(rs.getInt("performance"));
                employes.add(e);
            }
        } catch (SQLException ex) {
            // PROBLÈME : exception avalée (printStackTrace) → l'appelant reçoit une liste vide sans savoir qu'il y a eu une erreur
            ex.printStackTrace();
        }
        return employes;
    }

    public Employe findByNom(String nom) {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement statement = connection.createStatement();
            // PROBLÈME : INJECTION SQL — la valeur est collée dans la requête
            //            (nom = "x' OR '1'='1" renvoie tout) → requête paramétrée avec "?"
            ResultSet rs = statement.executeQuery("SELECT * FROM employees WHERE nom = '" + nom + "'");
            if (rs.next()) {
                // PROBLÈME : mapping copié-collé dans chaque méthode → un seul RowMapper réutilisé
                Employe e = new Employe();
                e.setId(rs.getLong("id"));
                e.setNom(rs.getString("nom"));
                return e;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        // PROBLÈME : renvoie null → risque de NullPointerException chez l'appelant (→ Optional)
        return null;
    }

    public double performanceMoyenne() {
        List<Employe> employes = findAll();
        int somme = 0;
        for (Employe e : employes) {
            somme += e.getPerformance();
        }
        // PROBLÈME : 1) division par zéro si la liste est vide
        //            2) les performances NULL (devenues 0) sont comptées → moyenne trop basse
        //            3) division entière : somme / size donne un int (2.5 → 2) → caster en double
        return somme / employes.size();
    }

    public List<Employe> employesAnciens() {
        List<Employe> resultat = new ArrayList<>();
        for (Employe e : findAll()) {
            // PROBLÈME : valeur métier "5 ans" EN DUR → application.properties + @Value
            // PROBLÈME : filtre en Java après avoir chargé TOUTE la table → filtrer en SQL (WHERE)
            if (e.getAncienneteAnnees() > 5) {
                resultat.add(e);
            }
        }
        return resultat;
    }
}
