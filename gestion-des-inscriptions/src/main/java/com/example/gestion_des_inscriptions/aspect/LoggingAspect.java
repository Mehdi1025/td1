package com.example.gestion_des_inscriptions.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/*
 * QUESTION 1.16 : aspect Spring AOP qui intercepte les appels de méthodes et logge
 *   1. le nom de la méthode appelée
 *   2. son temps d'exécution
 *
 * Vocabulaire AOP (Programmation Orientée Aspect, cours séance 2 : "ajouter un comportement AUTOUR
 * des méthodes : transactions, sécurité, logs") :
 *   - Aspect     : la classe qui contient le comportement transversal (@Aspect + @Component)
 *   - Pointcut   : QUELLES méthodes on intercepte (expression "execution(...)")
 *   - Advice     : QUAND on agit : @Before (avant), @After (après), @AfterReturning, @AfterThrowing,
 *                  @Around (autour : avant ET après, permet de mesurer le temps)
 *   - JoinPoint  : l'appel intercepté (nom de la méthode, arguments...)
 * Dépendance : spring-boot-starter-aspectj (Spring Boot 4) / spring-boot-starter-aop (Spring Boot 3).
 *
 * Exemple dans la console :
 *   [AOP] InscriptionService.inscrire(..) exécutée en 12 ms
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // Toutes les méthodes de toutes les classes des packages service et controller (et sous-packages)
    @Pointcut("execution(* com.example.gestion_des_inscriptions.service..*(..))"
            + " || execution(* com.example.gestion_des_inscriptions.controller..*(..))")
    public void methodesApplication() {
    }

    @Around("methodesApplication()")
    public Object loggerTempsExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String methode = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "(..)";
        long debut = System.currentTimeMillis();
        try {
            return joinPoint.proceed();                  // ← exécute la vraie méthode
        } finally {
            long duree = System.currentTimeMillis() - debut;
            log.info("[AOP] {} exécutée en {} ms", methode, duree);
        }
    }
}

/*
 * =====================================================================================
 * VARIANTES AOP
 * =====================================================================================
 * 1) Logger seulement AVANT l'appel (nom + arguments) :
 *        @Before("methodesApplication()")
 *        public void avant(JoinPoint jp) {
 *            log.info("Appel de {} avec {}", jp.getSignature().getName(), java.util.Arrays.toString(jp.getArgs()));
 *        }
 *
 * 2) Logger les erreurs :
 *        @AfterThrowing(pointcut = "methodesApplication()", throwing = "ex")
 *        public void erreur(JoinPoint jp, Throwable ex) { log.warn("{} a levé {}", jp.getSignature().getName(), ex.getMessage()); }
 *
 * 3) Intercepter seulement les méthodes portant une annotation (Exercice 2 bonus @AuditAction) :
 *        @AfterReturning("@annotation(auditAction)") → voir audit/AuditAspect.java
 *
 * 4) Autres pointcuts :
 *        execution(* com.example..service.InscriptionService.*(..))   une seule classe
 *        within(com.example.gestion_des_inscriptions.service..*)       tout un package
 *        @within(org.springframework.stereotype.Service)              toutes les classes @Service
 *
 * 5) @Transactional est lui-même un aspect fourni par Spring (transaction ouverte avant, validée après).
 * 6) Limite : un appel INTERNE (une méthode qui en appelle une autre de la MÊME classe) n'est pas
 *    intercepté, car il ne passe pas par le proxy Spring.
 */
