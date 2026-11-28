package com.example.maintenance.employes;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * Endpoints REST du cas JDBC (consultation publique). Tester dans le navigateur :
 *   http://localhost:8080/employes
 *   http://localhost:8080/employes/anciens                 (ancienneté > employe.anciennete.min)
 *   http://localhost:8080/employes/actifs/par-derniere-connexion
 *   http://localhost:8080/stats/performance-moyenne        (comme "/stats/moyenne-echecs" déjà fourni)
 */
@RestController
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    @GetMapping("/employes")
    public List<Employe> tous() {
        return employeService.listerTous();
    }

    @GetMapping("/employes/anciens")
    public List<Employe> anciens() {
        return employeService.listerAnciens();
    }

    @GetMapping("/employes/actifs/par-derniere-connexion")
    public List<Employe> actifsParDerniereConnexion() {
        return employeService.listerActifsParDerniereConnexion();
    }

    // Quand le sujet dit "l'endpoint est déjà mis à disposition", il ressemble à ceci :
    // ton travail est seulement d'écrire la méthode du SERVICE qu'il appelle (garder son nom exact).
    @GetMapping("/stats/performance-moyenne")
    public double performanceMoyenne() {
        return employeService.performanceMoyenne();
    }
}
