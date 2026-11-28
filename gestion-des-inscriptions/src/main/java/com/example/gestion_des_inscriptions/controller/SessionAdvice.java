package com.example.gestion_des_inscriptions.controller;

import com.example.gestion_des_inscriptions.model.Participant;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/*
 * QUESTION 1.9 : rendre le participant connecté (stocké en SESSION) visible sur TOUTES les pages.
 *
 * @ControllerAdvice  → s'applique à tous les contrôleurs.
 * @ModelAttribute    → avant chaque page, la valeur renvoyée est ajoutée au Model sous le nom
 *                      "participantConnecte" → dans n'importe quelle vue : ${participantConnecte}
 *
 * getSession(false) : lit la session SANS en créer une si l'utilisateur n'en a pas encore.
 */
@ControllerAdvice
public class SessionAdvice {

    // Nom de la clé en session (une seule écriture → pas de faute de frappe entre les classes)
    public static final String PARTICIPANT_CONNECTE = "participantConnecte";

    @ModelAttribute(PARTICIPANT_CONNECTE)
    public Participant participantConnecte(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session == null) ? null : (Participant) session.getAttribute(PARTICIPANT_CONNECTE);
    }
}
