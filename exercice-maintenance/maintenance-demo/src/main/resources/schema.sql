-- Table du cas "JDBC" (exercice Employés 2024 / Utilisateurs 2026).
-- Spring Boot exécute ce fichier au démarrage (spring.sql.init.mode=always).
-- "Adapter la table si nécessaire" = ajouter ici les colonnes demandées par l'énoncé.
CREATE TABLE IF NOT EXISTS employees (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    poste          VARCHAR(100),
    date_embauche  DATE NOT NULL,       -- ancienneté calculée à partir de cette date
    performance    INT,                 -- peut être NULL ("non renseignée") → ignorée dans la moyenne
    actif          BOOLEAN DEFAULT TRUE,
    derniere_connexion TIMESTAMP        -- pour le cas "trier par dernière connexion"
);
