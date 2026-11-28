package com.example.maintenance.employes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/*
 * Service du cas JDBC : les RÈGLES (calcul de la date limite, moyenne, tri) sont ici,
 * le DAO ne fait qu'exécuter le SQL.
 */
@Service
public class EmployeService {

    private final EmployeDao employeDao;
    private final int ancienneteMinAnnees;

    // Cas "@Value" : la valeur "5 ans" est externalisée dans application.properties (employe.anciennete.min=5)
    // ":5" = valeur par défaut si la propriété est absente
    public EmployeService(EmployeDao employeDao,
                          @Value("${employe.anciennete.min:5}") int ancienneteMinAnnees) {
        this.employeDao = employeDao;
        this.ancienneteMinAnnees = ancienneteMinAnnees;
    }

    public List<Employe> listerTous() {
        return employeDao.findAll();
    }

    // Cas 1 : employés ayant PLUS de N ans d'ancienneté
    // "plus de N ans" = "embauché AVANT (aujourd'hui - N ans)" → la base fait juste un "<"
    public List<Employe> listerAnciens() {
        LocalDate dateLimite = LocalDate.now().minusYears(ancienneteMinAnnees);
        return employeDao.findEmbauchesAvant(dateLimite);
    }

    // Cas 2 : moyenne en IGNORANT les valeurs non renseignées (version SQL)
    public double performanceMoyenne() {
        Double moyenne = employeDao.performanceMoyenne();
        return moyenne != null ? moyenne : 0.0;         // aucune valeur → 0 (pas de null, pas de division par 0)
    }

    // Cas 2 bis : même calcul en Java (si on n'a qu'un findAll)
    public double performanceMoyenneEnJava() {
        return employeDao.findAll().stream()
                .map(Employe::getPerformance)
                .filter(Objects::nonNull)                 // ignore les non renseignées
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    // Cas 3 : actifs triés par dernière connexion décroissante (version SQL)
    public List<Employe> listerActifsParDerniereConnexion() {
        return employeDao.findActifsParDerniereConnexionDesc();
    }

    // Cas 3 bis : même tri en Java
    public List<Employe> listerActifsParDerniereConnexionEnJava() {
        return employeDao.findAll().stream()
                .filter(e -> Boolean.TRUE.equals(e.getActif()))
                .sorted(Comparator.comparing(Employe::getDerniereConnexion,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
}
