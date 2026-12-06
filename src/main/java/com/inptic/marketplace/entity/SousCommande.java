package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Part d'une commande qui revient a un seul vendeur : son statut, son montant, la commission de la plateforme. */
@Entity
@Table(name = "sous_commande")
@Getter @Setter
public class SousCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vendeur_id")
    private Vendeur vendeur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSousCommande statut = StatutSousCommande.EN_ATTENTE;

    @Column(precision = 12, scale = 0)
    private BigDecimal montant = BigDecimal.ZERO;

    /** Commission de la plateforme = montant x taux (10 % par defaut). */
    @Column(precision = 12, scale = 0)
    private BigDecimal commission = BigDecimal.ZERO;

    @OneToMany(mappedBy = "sousCommande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();
}
