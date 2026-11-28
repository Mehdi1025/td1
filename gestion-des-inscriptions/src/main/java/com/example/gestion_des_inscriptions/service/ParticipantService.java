package com.example.gestion_des_inscriptions.service;

import com.example.gestion_des_inscriptions.exception.RegleMetierException;
import com.example.gestion_des_inscriptions.exception.RessourceIntrouvableException;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.repository.InscriptionRepository;
import com.example.gestion_des_inscriptions.repository.ParticipantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * QUESTION 1.4 : couche service de Participant (CRUD via le repository).
 *
 * POURQUOI UNE COUCHE SERVICE AU LIEU D'UTILISER LE REPOSITORY DANS LE CONTRÔLEUR ?
 * 1. Séparation des responsabilités : contrôleur = HTTP (paramètres, vues, redirections),
 *    repository = accès aux données, service = logique métier.
 * 2. Règles métier centralisées : écrites une seule fois (ex. email unique), appliquées partout
 *    (pages web, API REST, tests) ; impossible de les contourner.
 * 3. Transactions : plusieurs opérations en "tout ou rien" grâce à @Transactional.
 * 4. Maintenance et tests : on teste les règles sans serveur web, on change l'accès aux données
 *    sans toucher aux contrôleurs.
 */
@Service
public class ParticipantService {

    private final ParticipantRepository participantRepository;
    private final InscriptionRepository inscriptionRepository;

    // Injection de dépendances par constructeur (Spring fournit les repositories ; jamais de "new")
    public ParticipantService(ParticipantRepository participantRepository,
                              InscriptionRepository inscriptionRepository) {
        this.participantRepository = participantRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    // READ : tous
    public List<Participant> listerTous() {
        return participantRepository.findAll();
    }

    // READ : un seul (findById renvoie un Optional = "boîte" éventuellement vide)
    public Participant trouver(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Participant introuvable (id " + id + ")."));
    }

    // CREATE / UPDATE : id null → INSERT ; id rempli → UPDATE
    public Participant enregistrer(Participant participant) {
        // Règle : un email ne peut être utilisé qu'une fois (on vérifie AVANT, pour un message clair
        // au lieu d'une erreur SQL "unique constraint violation")
        if (participant.getId() == null && participantRepository.existsByEmailIgnoreCase(participant.getEmail())) {
            throw new RegleMetierException("Un participant avec l'email " + participant.getEmail() + " existe déjà.");
        }
        return participantRepository.save(participant);
    }

    // DELETE : d'abord ses inscriptions (clé étrangère), puis le participant — en "tout ou rien"
    @Transactional
    public void supprimer(Long id) {
        inscriptionRepository.deleteByParticipantId(id);
        participantRepository.deleteById(id);
    }
}
