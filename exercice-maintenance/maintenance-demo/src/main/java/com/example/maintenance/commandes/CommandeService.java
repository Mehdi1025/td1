package com.example.maintenance.commandes;

import com.example.maintenance.audit.AuditAction;
import com.example.maintenance.commun.RegleMetierException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;

    public CommandeService(CommandeRepository commandeRepository, ClientRepository clientRepository) {
        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
    }

    public List<Client> listerClients() {
        return clientRepository.findAll();
    }

    public List<Commande> listerCommandes() {
        return commandeRepository.findAll();
    }

    public Commande trouver(Long id) {
        // findById(id).get() sans test = PROBLÈME classique (NoSuchElementException) → orElseThrow avec message
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Commande introuvable (id " + id + ")."));
    }

    public List<Commande> rechercher(String produit) {
        if (produit == null || produit.isBlank()) {
            return commandeRepository.findAll();
        }
        return commandeRepository.findByProduitContainingIgnoreCase(produit.trim());
    }

    // Création : réservée aux utilisateurs authentifiés (règle dans SecurityConfig) + journalisée (@AuditAction)
    @AuditAction("Création d'une commande")
    public Commande creer(CommandeRequest requete) {
        if (requete == null || requete.clientId() == null) {
            throw new RegleMetierException("clientId est obligatoire.");
        }
        if (requete.produit() == null || requete.produit().isBlank()) {
            throw new RegleMetierException("Le produit est obligatoire.");
        }
        if (requete.quantite() == null || requete.quantite() <= 0) {
            throw new RegleMetierException("La quantité doit être supérieure à 0.");
        }
        Client client = clientRepository.findById(requete.clientId())
                .orElseThrow(() -> new RegleMetierException("Client introuvable (id " + requete.clientId() + ")."));

        Commande commande = new Commande();
        commande.setClient(client);
        commande.setProduit(requete.produit().trim());
        commande.setQuantite(requete.quantite());
        commande.setDateCommande(LocalDate.now());
        return commandeRepository.save(commande);
    }

    @AuditAction("Suppression d'une commande")
    public void supprimer(Long id) {
        trouver(id);
        commandeRepository.deleteById(id);
    }
}
