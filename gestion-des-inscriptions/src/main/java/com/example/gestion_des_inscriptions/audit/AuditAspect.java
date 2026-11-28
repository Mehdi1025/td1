package com.example.gestion_des_inscriptions.audit;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * BONUS EXERCICE 2 (2.4) : aspect qui écrit dans un FICHIER chaque appel d'une méthode @AuditAction :
 *   - le nom de la méthode
 *   - la date et l'heure de l'action
 *
 * @AfterReturning(@annotation(auditAction)) : s'exécute APRÈS une méthode annotée qui s'est bien terminée
 * (une action refusée par une règle métier n'est donc pas journalisée comme "faite").
 * Fichier : propriété audit.fichier (application.properties), par défaut logs/audit.log.
 */
@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path fichier;

    public AuditAspect(@Value("${audit.fichier:logs/audit.log}") String cheminFichier) {
        this.fichier = Path.of(cheminFichier);
    }

    @AfterReturning("@annotation(auditAction)")
    public void journaliser(JoinPoint joinPoint, AuditAction auditAction) {
        String ligne = LocalDateTime.now().format(FORMAT)
                + " | " + joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName()
                + (auditAction.value().isBlank() ? "" : " | " + auditAction.value())
                + System.lineSeparator();
        try {
            if (fichier.getParent() != null) {
                Files.createDirectories(fichier.getParent());
            }
            Files.writeString(fichier, ligne, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("Impossible d'écrire dans le fichier d'audit {}", fichier, e);
        }
    }
}
