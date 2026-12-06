package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.Commande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    Page<Commande> findByAcheteurIdOrderByDateCommandeDesc(Long acheteurId, Pageable pageable);
}
