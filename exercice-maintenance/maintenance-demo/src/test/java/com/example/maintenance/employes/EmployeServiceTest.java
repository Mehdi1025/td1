package com.example.maintenance.employes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/*
 * TEST UNITAIRE : on teste le SERVICE seul. Le DAO est remplacé par un faux objet (mock Mockito) :
 * pas de base de données, pas de Spring → rapide et ciblé.
 * Structure de chaque test : Arrange (préparer) → Act (appeler) → Assert (vérifier).
 */
class EmployeServiceTest {

    private EmployeDao employeDao;
    private EmployeService employeService;

    @BeforeEach
    void setUp() {
        employeDao = mock(EmployeDao.class);                  // faux DAO
        employeService = new EmployeService(employeDao, 5);   // vrai service, ancienneté min = 5 ans
    }

    @Test
    void listerAnciens_utiliseLaDateLimiteAujourdhuiMoinsNAns() {
        LocalDate dateLimite = LocalDate.now().minusYears(5);
        when(employeDao.findEmbauchesAvant(dateLimite)).thenReturn(List.of(employe("Alice", 8)));

        List<Employe> resultat = employeService.listerAnciens();

        assertThat(resultat).hasSize(1);
        verify(employeDao).findEmbauchesAvant(dateLimite);    // le service a calculé la bonne date
    }

    @Test
    void performanceMoyenne_renvoieZeroSiAucuneValeur() {
        when(employeDao.performanceMoyenne()).thenReturn(null);   // aucune performance renseignée

        assertThat(employeService.performanceMoyenne()).isEqualTo(0.0);
    }

    @Test
    void performanceMoyenneEnJava_ignoreLesValeursNonRenseignees() {
        when(employeDao.findAll()).thenReturn(List.of(
                employe("A", 8), employe("B", null), employe("C", 4)));

        // (8 + 4) / 2 = 6 — le null n'est PAS compté comme 0 (sinon on aurait 4)
        assertThat(employeService.performanceMoyenneEnJava()).isEqualTo(6.0);
    }

    private Employe employe(String nom, Integer performance) {
        Employe e = new Employe();
        e.setNom(nom);
        e.setPerformance(performance);
        e.setActif(true);
        return e;
    }
}
