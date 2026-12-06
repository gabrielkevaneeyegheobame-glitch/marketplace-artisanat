package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "vendeur")
@Getter @Setter
public class Vendeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    @NotBlank(message = "Le nom de la boutique est obligatoire")
    private String boutique;

    @Column(length = 1000)
    private String description;

    private String ville;
    private String telephone;
}
