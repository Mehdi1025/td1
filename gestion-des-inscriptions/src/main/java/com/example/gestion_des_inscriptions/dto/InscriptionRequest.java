package com.example.gestion_des_inscriptions.dto;

import com.example.gestion_des_inscriptions.model.StatutInscription;

/*
 * QUESTION 1.13 : corps JSON reçu par l'API REST (POST / PUT /api/v1/inscriptions).
 *
 * Pourquoi un DTO (Data Transfer Object) et pas l'entité Inscription directement ?
 *  - le client envoie des IDS (comme dans l'énoncé : participantId, evenementId),
 *    alors que l'entité contient des OBJETS Participant / Evenement ;
 *  - on ne laisse pas le client fixer l'id ni des champs internes.
 *
 * Exemple de JSON :
 *   { "participantId": 1, "evenementId": 2, "statut": "CONFIRMEE" }
 *
 * "record" (Java 16+) = classe immuable avec constructeur + accesseurs générés (participantId()...).
 */
public record InscriptionRequest(Long participantId, Long evenementId, StatutInscription statut) {
}
