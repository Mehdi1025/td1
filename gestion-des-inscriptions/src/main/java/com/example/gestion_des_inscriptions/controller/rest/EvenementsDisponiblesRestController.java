package com.example.gestion_des_inscriptions.controller.rest;

import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.model.Evenement;
import com.example.gestion_des_inscriptions.service.EvenementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
 * QUESTION 1.14 : endpoint des événements disponibles (à venir), entre une date de début et une date de fin.
 *
 *   GET /inscriptions/evenements-disponibles?dateDebut=2026-12-01&dateFin=2026-12-31
 *
 *  - dateDebut, dateFin : format AAAA-MM-JJ (@DateTimeFormat ISO), facultatives
 *  - dateDebut absente ou passée → aujourd'hui ; dateFin absente → pas de limite (voir EvenementService)
 *
 * Classe séparée de InscriptionRestController car l'URL demandée ne commence pas par /api/v1/inscriptions.
 */
@RestController
@Tag(name = "Événements disponibles", description = "Événements à venir entre deux dates")
public class EvenementsDisponiblesRestController {

    private final EvenementService evenementService;

    public EvenementsDisponiblesRestController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }

    @GetMapping("/inscriptions/evenements-disponibles")
    @Operation(summary = "Lister les événements à venir entre deux dates")
    public List<Evenement> evenementsDisponibles(
            @Parameter(description = "Date de début (AAAA-MM-JJ), défaut : aujourd'hui")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin (AAAA-MM-JJ), facultative")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return evenementService.listerDisponibles(dateDebut, dateFin);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<Map<String, String>> regleMetier(RegleMetierException e) {
        return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));   // ex. dateFin < dateDebut
    }
}
