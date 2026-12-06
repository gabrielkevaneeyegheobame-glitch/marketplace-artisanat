package com.inptic.marketplace.dto;

import com.inptic.marketplace.entity.Produit;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class LignePanier {
    private Produit produit;
    private int quantite;

    public BigDecimal getSousTotal() {
        return produit.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}
