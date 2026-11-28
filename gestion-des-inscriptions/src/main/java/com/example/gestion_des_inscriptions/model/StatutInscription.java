package com.example.gestion_des_inscriptions.model;

/*
 * QUESTION 1.7 : statut d'une inscription (confirmée, en attente, annulée).
 * Liste FERMÉE de valeurs → enum. Stocké en texte grâce à @Enumerated(EnumType.STRING) dans Inscription.
 * Libellé : "Confirmée" contient un accent et une majuscule → impossible comme nom de valeur Java,
 * on garde CONFIRMEE pour le code/la base et "Confirmée" pour l'affichage (${i.statut.libelle}).
 */
public enum StatutInscription {

    CONFIRMEE("Confirmée"),
    EN_ATTENTE("En attente"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutInscription(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

/*
 * =====================================================================================
 * IDÉES DES AUTRES SUJETS SUR LES ENUMS
 * =====================================================================================
 *
 * 1) Enum simple (valeurs déjà affichables) — Accès serveurs :
 *        public enum Environnement { DEV, STAGING, PROD }
 *        public enum NiveauAcces { LECTURE, ECRITURE, ADMIN }
 *
 * 2) Enum avec libellé (espaces / accents à l'affichage) — Accès serveurs :
 *        public enum StatutServeur {
 *            ACTIF("Actif"), HORS_LIGNE("Hors ligne"), MAINTENANCE("Maintenance");
 *            private final String libelle;
 *            StatutServeur(String libelle) { this.libelle = libelle; }
 *            public String getLibelle() { return libelle; }
 *        }
 *        public enum StatutDemande { EN_ATTENTE("En attente"), APPROUVEE("Approuvée"), REJETEE("Rejetée"); ... }
 *
 * 3) Bibliothèque (statut d'un emprunt "En cours", "Terminé") :
 *        public enum StatutEmprunt { EN_COURS("En cours"), TERMINE("Terminé"); ... }
 *
 * 4) Version "minuscules" (ex. public enum statut { confirmee, en_attente, annulee })
 *    → fonctionne, mais convention Java : type avec MAJUSCULE, valeurs en MAJUSCULES.
 *
 * 5) Toujours @Enumerated(EnumType.STRING) dans l'entité : par défaut (ORDINAL) la base
 *    stocke 0, 1, 2 → si on change l'ordre des valeurs, toutes les données deviennent fausses.
 *
 * 6) Remplir un <select> avec les valeurs d'un enum : dans le contrôleur
 *        @ModelAttribute("statuts") public StatutInscription[] statuts() { return StatutInscription.values(); }
 *    et dans la vue
 *        <option th:each="s : ${statuts}" th:value="${s}" th:text="${s.libelle}"></option>
 *    (dans un formulaire : "" → null automatiquement pour un critère de recherche optionnel)
 *
 * 7) Tester un statut "interdit" dans un service (Accès serveurs : Hors ligne / Maintenance) :
 *        if (serveur.getStatut() != StatutServeur.ACTIF) throw new RegleMetierException("...");
 *    (tester l'inverse est plus court et reste juste si on ajoute un statut)
 */
