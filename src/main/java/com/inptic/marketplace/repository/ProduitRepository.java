package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.Produit;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Page<Produit> findByActifTrueAndNomContainingIgnoreCase(String nom, Pageable pageable);

    Page<Produit> findByActifTrueAndNomContainingIgnoreCaseAndCategorieId(String nom, Long categorieId, Pageable pageable);

    Page<Produit> findByVendeurIdAndActifTrue(Long vendeurId, Pageable pageable);

    long countByVendeurIdAndActifTrue(Long vendeurId);

    long countByActifTrue();

    long countByCategorieId(Long categorieId);

    /** Verrouille les lignes pendant la transaction : deux acheteurs ne peuvent pas prendre le meme dernier article. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produit p where p.id in :ids")
    List<Produit> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
