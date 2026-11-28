package com.example.gestion_des_inscriptions.exception;

/*
 * Cas particulier de règle métier : l'élément demandé n'existe pas (id inconnu).
 * Utile pour l'API REST : on renvoie alors un code HTTP 404 (Not Found) au lieu de 400.
 */
public class RessourceIntrouvableException extends RegleMetierException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
