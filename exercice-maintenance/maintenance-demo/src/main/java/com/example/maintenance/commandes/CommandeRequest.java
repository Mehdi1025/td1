package com.example.maintenance.commandes;

// Corps JSON de POST /api/commandes : {"clientId":1,"produit":"Clavier","quantite":2}
public record CommandeRequest(Long clientId, String produit, Integer quantite) {
}
