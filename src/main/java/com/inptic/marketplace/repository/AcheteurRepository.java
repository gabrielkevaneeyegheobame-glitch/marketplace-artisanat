package com.inptic.marketplace.repository;

import com.inptic.marketplace.entity.Acheteur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcheteurRepository extends JpaRepository<Acheteur, Long> {
    Optional<Acheteur> findByUtilisateurEmail(String email);
}
