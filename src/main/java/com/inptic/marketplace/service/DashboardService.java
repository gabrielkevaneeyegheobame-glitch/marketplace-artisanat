package com.inptic.marketplace.service;

import com.inptic.marketplace.dto.StatsAdmin;
import com.inptic.marketplace.dto.StatsVendeur;
import com.inptic.marketplace.entity.SousCommande;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.repository.CommandeRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import com.inptic.marketplace.repository.SousCommandeRepository;
import com.inptic.marketplace.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/** Tableaux de bord (exigence S7) : plus de trois indicateurs chiffres par espace. */
@Service
public class DashboardService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;
    private final SousCommandeRepository sousCommandeRepository;

    public DashboardService(UtilisateurRepository utilisateurRepository, ProduitRepository produitRepository,
                            CommandeRepository commandeRepository, SousCommandeRepository sousCommandeRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.produitRepository = produitRepository;
        this.commandeRepository = commandeRepository;
        this.sousCommandeRepository = sousCommandeRepository;
    }

    public StatsAdmin statsAdmin() {
        List<SousCommande> valides = sousCommandeRepository.findAll().stream()
                .filter(s -> s.getStatut() != StatutSousCommande.ANNULEE).toList();
        BigDecimal ca = valides.stream().map(SousCommande::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal commissions = valides.stream().map(SousCommande::getCommission).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new StatsAdmin(utilisateurRepository.count(), produitRepository.countByActifTrue(),
                commandeRepository.count(), ca, commissions);
    }

    public StatsVendeur statsVendeur(Vendeur vendeur) {
        List<SousCommande> toutes = sousCommandeRepository.findByVendeurId(vendeur.getId());
        List<SousCommande> valides = toutes.stream().filter(s -> s.getStatut() != StatutSousCommande.ANNULEE).toList();
        BigDecimal ca = valides.stream().map(SousCommande::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal commissions = valides.stream().map(SousCommande::getCommission).reduce(BigDecimal.ZERO, BigDecimal::add);
        long enAttente = toutes.stream().filter(s -> s.getStatut() == StatutSousCommande.EN_ATTENTE).count();
        return new StatsVendeur(produitRepository.countByVendeurIdAndActifTrue(vendeur.getId()),
                valides.size(), enAttente, ca, commissions, ca.subtract(commissions));
    }
}
