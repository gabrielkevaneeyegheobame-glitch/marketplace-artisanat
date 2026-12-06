package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Paiement simule : aucune vraie banque, juste un enregistrement reussi ou en echec. */
@Entity
@Table(name = "paiement")
@Getter @Setter
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "commande_id", unique = true)
    private Commande commande;

    @Column(precision = 12, scale = 0)
    private BigDecimal montant;

    /** Ex. AIRTEL_MONEY, MOOV_MONEY, CARTE (simules). */
    private String mode;

    @Enumerated(EnumType.STRING)
    private StatutPaiement statut;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement = LocalDateTime.now();
}
