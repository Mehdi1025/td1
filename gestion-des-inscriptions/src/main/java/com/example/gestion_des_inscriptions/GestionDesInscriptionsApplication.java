package com.example.gestion_des_inscriptions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * Classe de démarrage (générée par Spring Initializr).
 * @SpringBootApplication = configuration automatique + scan des composants
 * (@Controller, @Service, @Repository, @Entity...) de CE package et de ses SOUS-packages.
 * ⚠️ Toute classe placée hors de com.example.gestion_des_inscriptions n'est pas vue par Spring.
 */
@SpringBootApplication
public class GestionDesInscriptionsApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionDesInscriptionsApplication.class, args);
    }
}
