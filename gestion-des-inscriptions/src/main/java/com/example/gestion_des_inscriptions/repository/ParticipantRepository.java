package com.example.gestion_des_inscriptions.repository;

import com.example.gestion_des_inscriptions.model.Participant;
import org.springframework.data.jpa.repository.JpaRepository;

/*
 * QUESTION 1.3 : repository Spring Data JPA pour Participant.
 * extends JpaRepository<Participant, Long> → CRUD hérité, AUCUN code à écrire :
 *   save (INSERT si id null / UPDATE sinon), findAll, findById (Optional), deleteById, count, existsById.
 * <Participant, Long> = l'entité + le type de son @Id.
 */
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    // "Query method" : Spring écrit le SQL à partir du NOM → SELECT COUNT(*)>0 ... WHERE UPPER(email) = UPPER(?)
    boolean existsByEmailIgnoreCase(String email);
}
