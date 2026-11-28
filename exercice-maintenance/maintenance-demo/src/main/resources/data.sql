-- Données de test : des NULL exprès (performance, derniere_connexion) pour tester les cas "non renseigné"
INSERT INTO employees (nom, poste, date_embauche, performance, actif, derniere_connexion) VALUES
('Alice Martin',  'Développeuse',  '2015-03-01', 8,    TRUE,  '2026-11-20 09:15:00'),
('Bob Durand',    'Chef de projet','2019-09-15', 6,    TRUE,  '2026-06-02 14:00:00'),
('Chloé Bernard', 'Analyste',      '2023-01-10', NULL, TRUE,  NULL),
('David Petit',   'Testeur',       '2010-05-20', 4,    FALSE, '2025-01-15 08:30:00'),
('Emma Moreau',   'Architecte',    '2018-11-05', NULL, TRUE,  '2026-11-27 18:45:00');
