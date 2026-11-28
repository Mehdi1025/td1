package com.example.maintenance.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * BONUS EXERCICE 2 (2.4) : annotation personnalisée @AuditAction.
 * Toute méthode annotée @AuditAction est journalisée dans un fichier (nom de méthode + date/heure)
 * par AuditAspect. Ici on l'utilise sur les actions importantes : créer une commande, supprimer (Films : ajouter, supprimer).
 *
 * @Target(METHOD)        → l'annotation se place sur une méthode
 * @Retention(RUNTIME)    → elle existe encore à l'exécution (indispensable pour que l'aspect la voie)
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditAction {

    // Description facultative : @AuditAction("Annulation d'une inscription")
    String value() default "";
}
