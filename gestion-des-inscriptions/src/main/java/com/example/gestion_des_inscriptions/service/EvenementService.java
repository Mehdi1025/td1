package com.example.gestion_des_inscriptions.service;

import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.exception.RessourceIntrouvableException;
import com.example.gestion_des_inscriptions.model.Evenement;
import com.example.gestion_des_inscriptions.repository.EvenementRepository;
import com.example.gestion_des_inscriptions.repository.InscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/*
 * QUESTION 1.4 : couche service de Evenement (CRUD) + 1.10 / 1.14 (événements disponibles).
 * (Intérêt d'une couche service : voir le commentaire de ParticipantService.)
 */
@Service
public class EvenementService {

    private final EvenementRepository evenementRepository;
    private final InscriptionRepository inscriptionRepository;

    public EvenementService(EvenementRepository evenementRepository,
                            InscriptionRepository inscriptionRepository) {
        this.evenementRepository = evenementRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    public List<Evenement> listerTous() {
        return evenementRepository.findAllByOrderByDateAsc();
    }

    public Evenement trouver(Long id) {
        return evenementRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Événement introuvable (id " + id + ")."));
    }

    public Evenement enregistrer(Evenement evenement) {
        return evenementRepository.save(evenement);
    }

    @Transactional
    public void supprimer(Long id) {
        inscriptionRepository.deleteByEvenementId(id);
        evenementRepository.deleteById(id);
    }

    /*
     * 1.10 / 1.14 : événements disponibles (= à venir), entre deux dates optionnelles.
     *  - dateDebut absente  → aujourd'hui (on ne montre pas les événements passés)
     *  - dateFin absente    → pas de limite
     *  - dateFin < dateDebut → erreur claire
     */
    public List<Evenement> listerDisponibles(LocalDate dateDebut, LocalDate dateFin) {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate debut = (dateDebut == null || dateDebut.isBefore(aujourdHui)) ? aujourdHui : dateDebut;

        if (dateFin == null) {
            return evenementRepository.findByDateGreaterThanEqualOrderByDateAsc(debut);
        }
        if (dateFin.isBefore(debut)) {
            throw new RegleMetierException("La date de fin (" + dateFin + ") est avant la date de début (" + debut + ").");
        }
        return evenementRepository.findByDateBetweenOrderByDateAsc(debut, dateFin);
    }
}
