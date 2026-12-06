package com.inptic.marketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class StatsAdmin {
    private long nbUtilisateurs;
    private long nbProduits;
    private long nbCommandes;
    private BigDecimal chiffreAffaires;
    private BigDecimal commissions;
}
