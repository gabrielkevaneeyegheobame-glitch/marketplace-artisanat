package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Avis;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.repository.AvisRepository;
import com.inptic.marketplace.repository.LigneCommandeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AvisServiceTest {

    @Mock private AvisRepository avisRepository;
    @Mock private LigneCommandeRepository ligneCommandeRepository;
    @Mock private ProduitService produitService;
    @Mock private JournalService journal;

    private AvisService service;
    private Acheteur acheteur;
    private Produit produit;

    @BeforeEach
    void preparer() {
        service = new AvisService(avisRepository, ligneCommandeRepository, produitService, journal);
        acheteur = new Acheteur();
        acheteur.setId(1L);
        produit = new Produit();
        produit.setId(7L);
        produit.setNom("Masque");
        when(produitService.trouver(7L)).thenReturn(produit);
        when(avisRepository.save(any(Avis.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void avisAvantLivraison_estRefuse() {
        when(ligneCommandeRepository.compterAchats(7L, 1L, StatutSousCommande.LIVREE)).thenReturn(0L);

        assertThrows(BusinessException.class, () -> service.ajouter(7L, acheteur, 5, "Super"));
        verify(avisRepository, never()).save(any());
    }

    @Test
    void avisApresLivraison_estAccepte() {
        when(ligneCommandeRepository.compterAchats(7L, 1L, StatutSousCommande.LIVREE)).thenReturn(1L);
        when(avisRepository.existsByProduitIdAndAcheteurId(7L, 1L)).thenReturn(false);

        Avis avis = service.ajouter(7L, acheteur, 4, "Très beau");

        assertEquals(4, avis.getNote());
        verify(avisRepository).save(any(Avis.class));
    }

    @Test
    void secondAvisSurLeMemeProduit_estRefuse() {
        when(ligneCommandeRepository.compterAchats(7L, 1L, StatutSousCommande.LIVREE)).thenReturn(1L);
        when(avisRepository.existsByProduitIdAndAcheteurId(7L, 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.ajouter(7L, acheteur, 5, "Encore"));
    }

    @Test
    void noteHorsIntervalle_estRefusee() {
        assertThrows(BusinessException.class, () -> service.ajouter(7L, acheteur, 0, ""));
        assertThrows(BusinessException.class, () -> service.ajouter(7L, acheteur, 6, ""));
    }

    @Test
    void peutNoter_seulementSiLivreEtPasEncoreNote() {
        when(ligneCommandeRepository.compterAchats(7L, 1L, StatutSousCommande.LIVREE)).thenReturn(1L);
        when(avisRepository.existsByProduitIdAndAcheteurId(7L, 1L)).thenReturn(false);
        assertTrue(service.peutNoter(7L, acheteur));

        when(avisRepository.existsByProduitIdAndAcheteurId(7L, 1L)).thenReturn(true);
        assertEquals(false, service.peutNoter(7L, acheteur));
    }
}
