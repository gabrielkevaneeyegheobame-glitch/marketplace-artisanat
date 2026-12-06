package com.inptic.marketplace.dto;

import com.inptic.marketplace.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class InscriptionDto {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "Adresse e-mail invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String motDePasse;

    @NotBlank(message = "Veuillez confirmer le mot de passe")
    private String confirmation;

    @NotNull(message = "Choisissez un type de compte")
    private Role role = Role.ACHETEUR;

    // Champs vendeur
    private String boutique;
    private String description;
    private String ville;

    // Champs acheteur
    private String adresseLivraison;

    private String telephone;
}
