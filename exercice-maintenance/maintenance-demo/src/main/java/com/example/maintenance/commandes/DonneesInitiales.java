package com.example.maintenance.commandes;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

// Clients et commandes de test (les tables JPA sont créées par Hibernate, donc pas dans data.sql)
@Configuration
public class DonneesInitiales {

    @Bean
    CommandLineRunner initialiserCommandes(ClientRepository clientRepository, CommandeRepository commandeRepository) {
        return args -> {
            if (clientRepository.count() == 0) {
                Client alice = clientRepository.save(new Client("Alice", "alice@client.fr"));
                clientRepository.save(new Client("Bob", "bob@client.fr"));

                Commande c = new Commande();
                c.setClient(alice);
                c.setProduit("Clavier");
                c.setQuantite(2);
                c.setDateCommande(LocalDate.now().minusDays(3));
                commandeRepository.save(c);
            }
        };
    }
}
