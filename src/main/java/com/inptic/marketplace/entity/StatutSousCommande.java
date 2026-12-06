package com.inptic.marketplace.entity;

import java.util.Arrays;
import java.util.List;

/**
 * Cycle de vie d'une sous-commande. On ne revient jamais en arriere :
 * EN_ATTENTE -> EXPEDIEE -> LIVREE, ou EN_ATTENTE -> ANNULEE.
 */
public enum StatutSousCommande {
    EN_ATTENTE("En attente"),
    EXPEDIEE("Expédiée"),
    LIVREE("Livrée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutSousCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean peutPasserA(StatutSousCommande cible) {
        return switch (this) {
            case EN_ATTENTE -> cible == EXPEDIEE || cible == ANNULEE;
            case EXPEDIEE -> cible == LIVREE;
            case LIVREE, ANNULEE -> false;
        };
    }

    public List<StatutSousCommande> suivants() {
        return Arrays.stream(values()).filter(this::peutPasserA).toList();
    }
}
