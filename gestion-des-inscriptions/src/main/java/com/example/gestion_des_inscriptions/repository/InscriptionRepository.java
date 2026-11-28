package com.example.gestion_des_inscriptions.repository;

import com.example.gestion_des_inscriptions.model.Inscription;
import com.example.gestion_des_inscriptions.model.StatutInscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
 * QUESTION 1.8 : repository de Inscription (CRUD hérité) + requêtes pour les règles métier.
 */
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    // Inscriptions d'un participant ("Mes inscriptions") → WHERE participant_id = ?
    List<Inscription> findByParticipantIdOrderByIdDesc(Long participantId);

    // 1.11 : le participant est-il DÉJÀ inscrit à cet événement ? (les inscriptions annulées ne comptent pas)
    //   → WHERE participant_id = ? AND evenement_id = ? AND statut <> ?
    boolean existsByParticipantIdAndEvenementIdAndStatutNot(Long participantId, Long evenementId,
                                                            StatutInscription statut);

    // Même vérification lors d'une MODIFICATION (PUT) : on exclut l'inscription modifiée elle-même
    boolean existsByParticipantIdAndEvenementIdAndStatutNotAndIdNot(Long participantId, Long evenementId,
                                                                    StatutInscription statut, Long id);

    // Supprimer un participant / un événement → supprimer d'abord ses inscriptions (clé étrangère)
    void deleteByParticipantId(Long participantId);

    void deleteByEvenementId(Long evenementId);
}
