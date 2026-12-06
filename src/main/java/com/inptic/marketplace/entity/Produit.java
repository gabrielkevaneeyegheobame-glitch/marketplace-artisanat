package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "produit")
@Getter @Setter
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du produit est obligatoire")
    private String nom;

    @Column(length = 2000)
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit etre positif")
    @Column(precision = 12, scale = 0)
    private BigDecimal prix; // en FCFA

    @Min(value = 0, message = "Le stock ne peut pas etre negatif")
    private int stock;

    /** Chemin du fichier image sur le disque (dossier configure dans application.properties). */
    @Column(name = "chemin_image")
    private String cheminImage;

    private boolean actif = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vendeur_id")
    private Vendeur vendeur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}
