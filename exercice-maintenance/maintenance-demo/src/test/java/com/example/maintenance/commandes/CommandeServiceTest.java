package com.example.maintenance.commandes;

import com.example.maintenance.commun.RegleMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * TEST UNITAIRE avec annotations Mockito :
 *   @Mock        → faux objet
 *   @InjectMocks → vrai objet qui reçoit les faux dans son constructeur
 */
@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private CommandeService commandeService;

    @Test
    void creer_enregistreLaCommande() {
        Client client = new Client("Alice", "alice@test.fr");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));

        Commande resultat = commandeService.creer(new CommandeRequest(1L, "Clavier", 2));

        assertThat(resultat.getProduit()).isEqualTo("Clavier");
        assertThat(resultat.getClient()).isEqualTo(client);
        assertThat(resultat.getDateCommande()).isNotNull();
        verify(commandeRepository).save(any(Commande.class));
    }

    @Test
    void creer_refuseUneQuantiteNulle() {
        assertThatThrownBy(() -> commandeService.creer(new CommandeRequest(1L, "Clavier", 0)))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("quantité");
        verify(commandeRepository, never()).save(any());     // rien n'a été enregistré
    }

    @Test
    void creer_refuseUnClientInconnu() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commandeService.creer(new CommandeRequest(99L, "Souris", 1)))
                .isInstanceOf(RegleMetierException.class);
    }
}
