package com.inptic.marketplace.service;

import com.inptic.marketplace.entity.Categorie;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.exception.ResourceNotFoundException;
import com.inptic.marketplace.repository.CategorieRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;
    private final JournalService journal;

    public CategorieService(CategorieRepository categorieRepository, ProduitRepository produitRepository,
                            JournalService journal) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
        this.journal = journal;
    }

    public List<Categorie> lister() {
        return categorieRepository.findAll(Sort.by("nom"));
    }

    public Categorie trouver(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"));
    }

    @Transactional
    public Categorie creer(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new BusinessException("Le nom de la catégorie est obligatoire.");
        }
        String propre = nom.trim();
        boolean existe = categorieRepository.findAll().stream().anyMatch(c -> c.getNom().equalsIgnoreCase(propre));
        if (existe) {
            throw new BusinessException("Cette catégorie existe déjà.");
        }
        Categorie c = new Categorie();
        c.setNom(propre);
        categorieRepository.save(c);
        journal.log("Création de la catégorie " + propre);
        return c;
    }

    @Transactional
    public void supprimer(Long id) {
        Categorie c = trouver(id);
        if (produitRepository.countByCategorieId(id) > 0) {
            throw new BusinessException("Impossible de supprimer « " + c.getNom() + " » : des produits l'utilisent.");
        }
        categorieRepository.delete(c);
        journal.log("Suppression de la catégorie " + c.getNom());
    }
}
