package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.SousCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SousCommandeRepository extends JpaRepository<SousCommande, Long> {
    Page<SousCommande> findByVendeurId(Long vendeurId, Pageable pageable);

    List<SousCommande> findByVendeurId(Long vendeurId);
}
