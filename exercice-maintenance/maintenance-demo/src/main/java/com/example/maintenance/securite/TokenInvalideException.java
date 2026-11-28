package com.example.maintenance.securite;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Levée par SecuredApiAspect ; @ResponseStatus → Spring répond 401 Unauthorized
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class TokenInvalideException extends RuntimeException {

    public TokenInvalideException(String message) {
        super(message);
    }
}
