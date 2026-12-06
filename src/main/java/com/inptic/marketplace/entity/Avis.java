package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Un seul avis par acheteur et par produit (contrainte d'unicite). Autorise seulement apres livraison (R2, dans le service). */
@Entity
@Table(name = "avis", uniqueConstraints = @UniqueConstraint(columnNames = {"produit_id", "acheteur_id"}))
@Getter @Setter
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id")
    private Produit produit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "acheteur_id")
    private Acheteur acheteur;

    @Min(value = 1, message = "La note minimale est 1")
    @Max(value = 5, message = "La note maximale est 5")
    private int note;

    @Column(length = 1000)
    private String commentaire;

    @Column(name = "date_avis")
    private LocalDateTime dateAvis = LocalDateTime.now();
}
