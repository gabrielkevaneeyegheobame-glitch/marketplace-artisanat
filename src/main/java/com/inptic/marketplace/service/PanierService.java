package com.inptic.marketplace.service;

import com.inptic.marketplace.dto.LignePanier;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Panier de l'acheteur : un exemplaire par session HTTP. */
@Service
@SessionScope
public class PanierService {

    private final ProduitService produitService;
    private final Map<Long, Integer> articles = new LinkedHashMap<>();

    public PanierService(ProduitService produitService) {
        this.produitService = produitService;
    }

    public void ajouter(Long produitId, int quantite) {
        if (quantite <= 0) {
            throw new BusinessException("La quantité doit être au moins 1.");
        }
        Produit p = produitService.trouverActif(produitId);
        int nouvelle = articles.getOrDefault(produitId, 0) + quantite;
        if (nouvelle > p.getStock()) {
            throw new BusinessException("Stock insuffisant pour « " + p.getNom() + " » (disponible : " + p.getStock() + ").");
        }
        articles.put(produitId, nouvelle);
    }

    public void modifier(Long produitId, int quantite) {
        if (quantite <= 0) {
            articles.remove(produitId);
            return;
        }
        Produit p = produitService.trouverActif(produitId);
        if (quantite > p.getStock()) {
            throw new BusinessException("Stock insuffisant pour « " + p.getNom() + " » (disponible : " + p.getStock() + ").");
        }
        articles.put(produitId, quantite);
    }

    public void retirer(Long produitId) {
        articles.remove(produitId);
    }

    public void vider() {
        articles.clear();
    }

    public Map<Long, Integer> contenu() {
        return new LinkedHashMap<>(articles);
    }

    public List<LignePanier> lignes() {
        List<LignePanier> lignes = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : articles.entrySet()) {
            lignes.add(new LignePanier(produitService.trouver(e.getKey()), e.getValue()));
        }
        return lignes;
    }

    public BigDecimal total() {
        return lignes().stream().map(LignePanier::getSousTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
