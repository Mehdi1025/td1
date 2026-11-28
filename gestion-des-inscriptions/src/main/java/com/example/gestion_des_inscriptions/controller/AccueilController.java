package com.example.gestion_des_inscriptions.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Page d'accueil : http://localhost:8080 → templates/accueil.html
 * (classe séparée car les autres contrôleurs ont un préfixe : /participants, /evenements...)
 */
@Controller
public class AccueilController {

    @GetMapping("/")
    public String accueil() {
        return "accueil";
    }
}
