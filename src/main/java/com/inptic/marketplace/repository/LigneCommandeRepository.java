package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.LigneCommande;
import com.inptic.marketplace.entity.StatutSousCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    boolean existsByProduitId(Long produitId);

    /** Nombre de lignes d'achat d'un produit par un acheteur, pour un statut donne (ex. LIVREE). */
    @Query("select count(l) from LigneCommande l where l.produit.id = :produitId "
            + "and l.sousCommande.statut = :statut "
            + "and l.sousCommande.commande.acheteur.id = :acheteurId")
    long compterAchats(@Param("produitId") Long produitId,
                       @Param("acheteurId") Long acheteurId,
                       @Param("statut") StatutSousCommande statut);
}
