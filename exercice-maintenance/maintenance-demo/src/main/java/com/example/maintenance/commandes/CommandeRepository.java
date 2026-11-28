package com.example.maintenance.commandes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByClientId(Long clientId);

    // Cas "recherche" (Films : rechercher par titre) : même principe
    List<Commande> findByProduitContainingIgnoreCase(String produit);
}
