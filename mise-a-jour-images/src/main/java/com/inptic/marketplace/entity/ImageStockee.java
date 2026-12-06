package com.inptic.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Image de produit stockee dans la base de donnees (le disque des hebergeurs gratuits est efface a chaque redemarrage). */
@Entity
@Table(name = "image_stockee")
@Getter @Setter
public class ImageStockee {

    /** Nom unique du fichier (UUID + extension), utilise dans l'adresse /uploads/{nom}. */
    @Id
    @Column(length = 100)
    private String nom;

    @Column(name = "type_contenu", nullable = false, length = 100)
    private String typeContenu;

    @Lob
    @Column(name = "donnees", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] donnees;
}
