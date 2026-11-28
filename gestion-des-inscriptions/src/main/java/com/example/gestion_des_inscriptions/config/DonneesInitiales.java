package com.example.gestion_des_inscriptions.config;

import com.example.gestion_des_inscriptions.model.Evenement;
import com.example.gestion_des_inscriptions.model.Participant;
import com.example.gestion_des_inscriptions.repository.EvenementRepository;
import com.example.gestion_des_inscriptions.repository.ParticipantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/*
 * FACULTATIF : données de test insérées au démarrage si la base est vide (pour tester tout de suite).
 * @Configuration + @Bean (cours séance 2 : 3e façon de déclarer un bean, "en code Java").
 * CommandLineRunner = code exécuté une fois au démarrage (équivalent d'un "seeder").
 */
@Configuration
public class DonneesInitiales {

    @Bean
    CommandLineRunner initialiserDonnees(ParticipantRepository participantRepository,
                                         EvenementRepository evenementRepository) {
        return args -> {
            if (participantRepository.count() == 0) {
                participantRepository.save(new Participant("Martin", "Alice", "alice@test.fr", "0611111111"));
                participantRepository.save(new Participant("Durand", "Bob", "bob@test.fr", "0622222222"));
                participantRepository.save(new Participant("Bernard", "Chloé", "chloe@test.fr", "0633333333"));
            }
            if (evenementRepository.count() == 0) {
                LocalDate aujourdHui = LocalDate.now();
                evenementRepository.save(new Evenement("Conférence Spring Boot", "Mulhouse", aujourdHui.plusDays(10), 25.0));
                evenementRepository.save(new Evenement("Hackathon MIAGE", "Strasbourg", aujourdHui.plusDays(30), 0.0));
                evenementRepository.save(new Evenement("Salon de l'emploi", "Colmar", aujourdHui.plusMonths(2), 5.5));
                evenementRepository.save(new Evenement("Atelier Java (passé)", "Mulhouse", aujourdHui.minusDays(7), 10.0));
            }
        };
    }
}
