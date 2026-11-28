package com.example.maintenance.securite;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/*
 * BONUS Commandes 2024 (2.4) : aspect qui protège les contrôleurs annotés @SecuredAPI.
 *
 *  - Pointcut : @within(SecuredAPI)     → toutes les méthodes d'une CLASSE annotée
 *               @annotation(SecuredAPI) → une MÉTHODE annotée
 *  - @Before  : on vérifie AVANT d'exécuter la méthode du contrôleur
 *  - Le token attendu est dans application.properties (api.token=...) → lu avec @Value
 *  - Header accepté : "Authorization: Bearer secret-token-123" (ou le token seul)
 *  - Token absent ou faux → TokenInvalideException → réponse 401 Unauthorized
 *
 * Récupérer la requête HTTP depuis un aspect (on n'est pas dans un contrôleur) :
 *   RequestContextHolder.currentRequestAttributes() → ServletRequestAttributes → getRequest()
 */
@Aspect
@Component
public class SecuredApiAspect {

    private final String tokenAttendu;

    public SecuredApiAspect(@Value("${api.token}") String tokenAttendu) {
        this.tokenAttendu = tokenAttendu;
    }

    @Before("@within(com.example.maintenance.securite.SecuredAPI)"
            + " || @annotation(com.example.maintenance.securite.SecuredAPI)")
    public void verifierToken() {
        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        String header = request.getHeader("Authorization");
        String token = (header != null && header.startsWith("Bearer ")) ? header.substring(7).trim() : header;

        if (token == null || !token.equals(tokenAttendu)) {
            throw new TokenInvalideException("Token absent ou invalide dans le header Authorization.");
        }
    }
}
