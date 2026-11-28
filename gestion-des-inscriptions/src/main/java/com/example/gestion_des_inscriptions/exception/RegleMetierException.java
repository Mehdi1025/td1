package com.example.gestion_des_inscriptions.exception;

/*
 * Exception levée par la couche SERVICE quand une règle métier n'est pas respectée
 * (ex. participant déjà inscrit). Le contrôleur l'attrape (try/catch) et affiche e.getMessage().
 * RuntimeException = exception "non vérifiée" : pas besoin de "throws" partout.
 */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
