package com.inptic.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class StatsVendeur {
    private long nbProduits;
    private long nbCommandes;
    private long nbEnAttente;
    private BigDecimal chiffreAffaires;
    private BigDecimal commissions;
    private BigDecimal netVendeur;
}
