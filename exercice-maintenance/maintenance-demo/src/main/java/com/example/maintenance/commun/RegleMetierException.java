package com.example.maintenance.commun;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/*
 * Exception métier : levée par un service quand une règle n'est pas respectée.
 * @ResponseStatus(BAD_REQUEST) : si elle remonte jusqu'à un contrôleur REST, Spring répond 400.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
