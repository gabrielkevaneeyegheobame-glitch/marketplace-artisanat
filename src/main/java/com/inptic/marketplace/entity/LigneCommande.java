package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_commande")
@Getter @Setter
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sous_commande_id")
    private SousCommande sousCommande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id")
    private Produit produit;

    private int quantite;

    /** Prix fige au moment de l'achat : il ne change pas si le vendeur modifie le prix plus tard. */
    @Column(name = "prix_unitaire", precision = 12, scale = 0)
    private BigDecimal prixUnitaire;

    /** Calcule, non stocke en base. */
    @Transient
    public BigDecimal getSousTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
