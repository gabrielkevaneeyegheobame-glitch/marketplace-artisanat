package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Commande;
import com.inptic.marketplace.entity.LigneCommande;
import com.inptic.marketplace.entity.Paiement;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.SousCommande;
import com.inptic.marketplace.entity.StatutPaiement;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.exception.AccesRefuseException;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.exception.ResourceNotFoundException;
import com.inptic.marketplace.repository.CommandeRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import com.inptic.marketplace.repository.SousCommandeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Coeur metier : passage de commande, scission par vendeur (R1), commission (R3),
 * gestion du stock et des statuts. Toutes les operations sensibles sont transactionnelles.
 */
@Service
public class CommandeService {

    public static final List<String> MODES_PAIEMENT = List.of("AIRTEL_MONEY", "MOOV_MONEY", "CARTE");

    private final CommandeRepository commandeRepository;
    private final SousCommandeRepository sousCommandeRepository;
    private final ProduitRepository produitRepository;
    private final JournalService journal;
    private final BigDecimal tauxCommission;

    public CommandeService(CommandeRepository commandeRepository, SousCommandeRepository sousCommandeRepository,
                           ProduitRepository produitRepository, JournalService journal,
                           @Value("${marketplace.commission-taux:0.10}") BigDecimal tauxCommission) {
        this.commandeRepository = commandeRepository;
        this.sousCommandeRepository = sousCommandeRepository;
        this.produitRepository = produitRepository;
        this.journal = journal;
        this.tauxCommission = tauxCommission;
    }

    /**
     * Transforme le panier en commande. Si tout n'est pas valide (stock, produit retire...),
     * la transaction est annulee : rien n'est enregistre et le stock reste intact.
     */
    @Transactional
    public Commande passerCommande(Acheteur acheteur, Map<Long, Integer> panier, String modePaiement) {
        if (panier == null || panier.isEmpty()) {
            throw new BusinessException("Votre panier est vide.");
        }
        if (modePaiement == null || !MODES_PAIEMENT.contains(modePaiement)) {
            throw new BusinessException("Mode de paiement invalide.");
        }

        Map<Long, Produit> produits = produitRepository.findAllByIdForUpdate(panier.keySet()).stream()
                .collect(Collectors.toMap(Produit::getId, Function.identity()));

        Commande commande = new Commande();
        commande.setAcheteur(acheteur);

        Map<Long, SousCommande> parVendeur = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entree : panier.entrySet()) {
            Produit p = produits.get(entree.getKey());
            int quantite = entree.getValue();
            if (p == null || !p.isActif()) {
                throw new BusinessException("Un produit de votre panier n'est plus disponible.");
            }
            if (quantite <= 0) {
                throw new BusinessException("Quantité invalide pour « " + p.getNom() + " ».");
            }
            if (p.getStock() < quantite) {
                throw new BusinessException("Stock insuffisant pour « " + p.getNom()
                        + " » (disponible : " + p.getStock() + ").");
            }
            p.setStock(p.getStock() - quantite);

            // R1 : une sous-commande par vendeur
            SousCommande sc = parVendeur.computeIfAbsent(p.getVendeur().getId(), id -> {
                SousCommande s = new SousCommande();
                s.setCommande(commande);
                s.setVendeur(p.getVendeur());
                return s;
            });

            LigneCommande ligne = new LigneCommande();
            ligne.setSousCommande(sc);
            ligne.setProduit(p);
            ligne.setQuantite(quantite);
            ligne.setPrixUnitaire(p.getPrix());
            sc.getLignes().add(ligne);

            BigDecimal sousTotal = p.getPrix().multiply(BigDecimal.valueOf(quantite));
            sc.setMontant(sc.getMontant().add(sousTotal));
            total = total.add(sousTotal);
        }

        // R3 : commission de la plateforme sur chaque sous-commande
        for (SousCommande sc : parVendeur.values()) {
            sc.setCommission(sc.getMontant().multiply(tauxCommission).setScale(0, RoundingMode.HALF_UP));
            commande.getSousCommandes().add(sc);
        }
        commande.setTotal(total);

        Paiement paiement = new Paiement();
        paiement.setCommande(commande);
        paiement.setMontant(total);
        paiement.setMode(modePaiement);
        paiement.setStatut(StatutPaiement.REUSSI); // paiement simule : toujours accepte
        commande.setPaiement(paiement);

        Commande enregistree = commandeRepository.save(commande);
        journal.log("Commande passée : " + total + " FCFA, " + parVendeur.size() + " vendeur(s)");
        return enregistree;
    }

    /** Un vendeur fait avancer SA sous-commande (R : pas de retour en arriere, commande livree verrouillee). */
    @Transactional
    public void changerStatut(Long sousCommandeId, Vendeur vendeur, StatutSousCommande cible) {
        SousCommande sc = sousCommandeRepository.findById(sousCommandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable"));
        if (!sc.getVendeur().getId().equals(vendeur.getId())) {
            throw new AccesRefuseException("Cette commande ne concerne pas votre boutique.");
        }
        if (!sc.getStatut().peutPasserA(cible)) {
            throw new BusinessException("Changement impossible : " + sc.getStatut().getLibelle()
                    + " → " + cible.getLibelle() + ".");
        }
        if (cible == StatutSousCommande.ANNULEE) {
            for (LigneCommande l : sc.getLignes()) {
                Produit p = l.getProduit();
                p.setStock(p.getStock() + l.getQuantite()); // le stock est restitue
            }
        }
        sc.setStatut(cible);
        journal.log("Sous-commande n°" + sc.getId() + " passée à « " + cible.getLibelle() + " »");
    }

    public Page<Commande> commandesDeLAcheteur(Acheteur acheteur, int page) {
        return commandeRepository.findByAcheteurIdOrderByDateCommandeDesc(acheteur.getId(),
                PageRequest.of(Math.max(page, 0), 8));
    }

    public Commande trouverPourAcheteur(Long id, Acheteur acheteur) {
        Commande c = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable"));
        if (!c.getAcheteur().getId().equals(acheteur.getId())) {
            throw new AccesRefuseException("Cette commande ne vous appartient pas.");
        }
        return c;
    }

    public Page<SousCommande> commandesDuVendeur(Vendeur vendeur, int page) {
        return sousCommandeRepository.findByVendeurId(vendeur.getId(),
                PageRequest.of(Math.max(page, 0), 8, Sort.by("id").descending()));
    }
}
