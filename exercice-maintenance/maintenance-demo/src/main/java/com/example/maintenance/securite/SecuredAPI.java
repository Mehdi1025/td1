package com.example.maintenance.securite;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * BONUS Commandes 2024 (2.4) : annotation @SecuredAPI.
 * Un contrôleur (ou une méthode) annoté @SecuredAPI exige un token valide dans le header "Authorization".
 * La vérification est faite par SecuredApiAspect (Spring AOP).
 *
 * TYPE   → sur une classe (tous ses endpoints sont protégés)
 * METHOD → sur une seule méthode
 * RUNTIME → l'annotation existe à l'exécution (sinon l'aspect ne la voit pas)
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SecuredAPI {
}
