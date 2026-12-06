package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Avis;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.repository.AvisRepository;
import com.inptic.marketplace.repository.LigneCommandeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AvisService {

    private final AvisRepository avisRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final ProduitService produitService;
    private final JournalService journal;

    public AvisService(AvisRepository avisRepository, LigneCommandeRepository ligneCommandeRepository,
                       ProduitService produitService, JournalService journal) {
        this.avisRepository = avisRepository;
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.produitService = produitService;
        this.journal = journal;
    }

    /** R2 : un avis n'est possible qu'apres livraison, et une seule fois par produit. */
    @Transactional
    public Avis ajouter(Long produitId, Acheteur acheteur, int note, String commentaire) {
        if (note < 1 || note > 5) {
            throw new BusinessException("La note doit être comprise entre 1 et 5.");
        }
        Produit produit = produitService.trouver(produitId);
        if (!aRecuLeProduit(produitId, acheteur)) {
            throw new BusinessException("Vous ne pouvez noter un produit qu'après sa livraison.");
        }
        if (avisRepository.existsByProduitIdAndAcheteurId(produitId, acheteur.getId())) {
            throw new BusinessException("Vous avez déjà donné votre avis sur ce produit.");
        }
        Avis avis = new Avis();
        avis.setProduit(produit);
        avis.setAcheteur(acheteur);
        avis.setNote(note);
        avis.setCommentaire(commentaire);
        avisRepository.save(avis);
        journal.log("Avis " + note + "/5 sur le produit « " + produit.getNom() + " »");
        return avis;
    }

    public boolean peutNoter(Long produitId, Acheteur acheteur) {
        return aRecuLeProduit(produitId, acheteur)
                && !avisRepository.existsByProduitIdAndAcheteurId(produitId, acheteur.getId());
    }

    public List<Avis> avisDuProduit(Long produitId) {
        return avisRepository.findByProduitIdOrderByDateAvisDesc(produitId);
    }

    public Double moyenne(Long produitId) {
        return avisRepository.moyenneParProduit(produitId);
    }

    private boolean aRecuLeProduit(Long produitId, Acheteur acheteur) {
        return ligneCommandeRepository.compterAchats(produitId, acheteur.getId(), StatutSousCommande.LIVREE) > 0;
    }
}
