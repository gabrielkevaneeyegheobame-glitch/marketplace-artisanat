package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByProduitIdOrderByDateAvisDesc(Long produitId);

    boolean existsByProduitIdAndAcheteurId(Long produitId, Long acheteurId);

    @Query("select avg(a.note) from Avis a where a.produit.id = :produitId")
    Double moyenneParProduit(@Param("produitId") Long produitId);
}
