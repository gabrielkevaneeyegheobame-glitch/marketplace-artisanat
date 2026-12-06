package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Commande;
import com.inptic.marketplace.entity.LigneCommande;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.SousCommande;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.exception.AccesRefuseException;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.repository.CommandeRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import com.inptic.marketplace.repository.SousCommandeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommandeServiceTest {

    @Mock private CommandeRepository commandeRepository;
    @Mock private SousCommandeRepository sousCommandeRepository;
    @Mock private ProduitRepository produitRepository;
    @Mock private JournalService journal;

    private CommandeService service;
    private Acheteur acheteur;
    private Vendeur vendeur1;
    private Vendeur vendeur2;

    @BeforeEach
    void preparer() {
        service = new CommandeService(commandeRepository, sousCommandeRepository, produitRepository,
                journal, new BigDecimal("0.10"));
        acheteur = new Acheteur();
        acheteur.setId(1L);
        vendeur1 = vendeur(10L);
        vendeur2 = vendeur(20L);
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Vendeur vendeur(Long id) {
        Vendeur v = new Vendeur();
        v.setId(id);
        return v;
    }

    private Produit produit(Long id, String nom, int prix, int stock, Vendeur v) {
        Produit p = new Produit();
        p.setId(id);
        p.setNom(nom);
        p.setPrix(BigDecimal.valueOf(prix));
        p.setStock(stock);
        p.setActif(true);
        p.setVendeur(v);
        return p;
    }

    @Test
    void panierVide_estRefuse() {
        assertThrows(BusinessException.class,
                () -> service.passerCommande(acheteur, new LinkedHashMap<>(), "CARTE"));
    }

    @Test
    void modeDePaiementInconnu_estRefuse() {
        Map<Long, Integer> panier = Map.of(1L, 1);
        assertThrows(BusinessException.class, () -> service.passerCommande(acheteur, panier, "BITCOIN"));
    }

    @Test
    void stockInsuffisant_estRefuseEtLeStockResteIntact() {
        Produit p = produit(1L, "Masque", 45000, 2, vendeur1);
        when(produitRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(p));

        BusinessException e = assertThrows(BusinessException.class,
                () -> service.passerCommande(acheteur, Map.of(1L, 5), "CARTE"));

        assertEquals(true, e.getMessage().contains("Stock insuffisant"));
        assertEquals(2, p.getStock());
    }

    @Test
    void commandeMultiVendeurs_estScindeeParVendeur() {
        Produit masque = produit(1L, "Masque", 45000, 5, vendeur1);
        Produit panier = produit(2L, "Panier", 12000, 10, vendeur2);
        Produit statuette = produit(3L, "Statuette", 38000, 5, vendeur1);
        when(produitRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(masque, panier, statuette));

        Map<Long, Integer> contenu = new LinkedHashMap<>();
        contenu.put(1L, 1);
        contenu.put(2L, 2);
        contenu.put(3L, 1);

        Commande commande = service.passerCommande(acheteur, contenu, "AIRTEL_MONEY");

        assertEquals(2, commande.getSousCommandes().size());
        SousCommande duVendeur1 = commande.getSousCommandes().stream()
                .filter(sc -> sc.getVendeur().getId().equals(10L)).findFirst().orElseThrow();
        assertEquals(2, duVendeur1.getLignes().size());
        assertEquals(0, new BigDecimal("83000").compareTo(duVendeur1.getMontant()));
        assertEquals(0, new BigDecimal("107000").compareTo(commande.getTotal()));
    }

    @Test
    void commission_estDeDixPourCent() {
        Produit p = produit(1L, "Natte", 20000, 5, vendeur1);
        when(produitRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(p));

        Commande commande = service.passerCommande(acheteur, Map.of(1L, 1), "MOOV_MONEY");

        assertEquals(0, new BigDecimal("2000").compareTo(commande.getSousCommandes().get(0).getCommission()));
    }

    @Test
    void commandeValide_decrementeLeStock() {
        Produit p = produit(1L, "Collier", 15000, 10, vendeur1);
        when(produitRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(p));

        service.passerCommande(acheteur, Map.of(1L, 3), "CARTE");

        assertEquals(7, p.getStock());
    }

    @Test
    void sousCommandeLivree_nePeutPlusChangerDeStatut() {
        SousCommande sc = sousCommande(vendeur1, StatutSousCommande.LIVREE);
        when(sousCommandeRepository.findById(5L)).thenReturn(Optional.of(sc));

        assertThrows(BusinessException.class,
                () -> service.changerStatut(5L, vendeur1, StatutSousCommande.EXPEDIEE));
        assertEquals(StatutSousCommande.LIVREE, sc.getStatut());
    }

    @Test
    void vendeurNePeutPasModifierLaCommandeDUnAutre() {
        SousCommande sc = sousCommande(vendeur1, StatutSousCommande.EN_ATTENTE);
        when(sousCommandeRepository.findById(5L)).thenReturn(Optional.of(sc));

        assertThrows(AccesRefuseException.class,
                () -> service.changerStatut(5L, vendeur2, StatutSousCommande.EXPEDIEE));
    }

    @Test
    void annulation_restitueLeStock() {
        Produit p = produit(1L, "Jarre", 22000, 4, vendeur1);
        SousCommande sc = sousCommande(vendeur1, StatutSousCommande.EN_ATTENTE);
        LigneCommande ligne = new LigneCommande();
        ligne.setProduit(p);
        ligne.setQuantite(2);
        sc.getLignes().add(ligne);
        when(sousCommandeRepository.findById(5L)).thenReturn(Optional.of(sc));

        service.changerStatut(5L, vendeur1, StatutSousCommande.ANNULEE);

        assertEquals(6, p.getStock());
        assertEquals(StatutSousCommande.ANNULEE, sc.getStatut());
    }

    private SousCommande sousCommande(Vendeur v, StatutSousCommande statut) {
        SousCommande sc = new SousCommande();
        sc.setId(5L);
        sc.setVendeur(v);
        sc.setStatut(statut);
        return sc;
    }
}
