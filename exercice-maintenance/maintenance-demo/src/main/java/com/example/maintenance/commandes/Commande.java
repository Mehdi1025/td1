package com.example.maintenance.commandes;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "commandes")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)              // plusieurs commandes → un client
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private String produit;

    @Column(nullable = false)
    private Integer quantite;

    private LocalDate dateCommande;

    public Commande() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getProduit() { return produit; }
    public void setProduit(String produit) { this.produit = produit; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }
}
