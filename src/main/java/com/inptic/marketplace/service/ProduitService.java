package com.inptic.marketplace.service;

import com.inptic.marketplace.dto.ProduitForm;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.exception.AccesRefuseException;
import com.inptic.marketplace.exception.ResourceNotFoundException;
import com.inptic.marketplace.repository.LigneCommandeRepository;
import com.inptic.marketplace.repository.ProduitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final CategorieService categorieService;
    private final FileStorageService fileStorage;
    private final JournalService journal;

    public ProduitService(ProduitRepository produitRepository, LigneCommandeRepository ligneCommandeRepository,
                          CategorieService categorieService, FileStorageService fileStorage, JournalService journal) {
        this.produitRepository = produitRepository;
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.categorieService = categorieService;
        this.fileStorage = fileStorage;
        this.journal = journal;
    }

    /** Recherche + tri + pagination du catalogue public (exigence S3). */
    public Page<Produit> rechercher(String q, Long categorieId, String tri, int page, int taille) {
        Sort sort = switch (tri == null ? "" : tri) {
            case "prix_asc" -> Sort.by("prix").ascending();
            case "prix_desc" -> Sort.by("prix").descending();
            case "nom" -> Sort.by("nom").ascending();
            default -> Sort.by("id").descending();
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), taille, sort);
        String motCle = q == null ? "" : q.trim();
        return categorieId == null
                ? produitRepository.findByActifTrueAndNomContainingIgnoreCase(motCle, pageable)
                : produitRepository.findByActifTrueAndNomContainingIgnoreCaseAndCategorieId(motCle, categorieId, pageable);
    }

    public Produit trouver(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable"));
    }

    /** Fiche publique : un produit retire du catalogue n'est plus visible. */
    public Produit trouverActif(Long id) {
        Produit p = trouver(id);
        if (!p.isActif()) {
            throw new ResourceNotFoundException("Produit introuvable");
        }
        return p;
    }

    public Page<Produit> listerDuVendeur(Vendeur vendeur, int page) {
        return produitRepository.findByVendeurIdAndActifTrue(vendeur.getId(),
                PageRequest.of(Math.max(page, 0), 8, Sort.by("id").descending()));
    }

    public Produit trouverPourVendeur(Long id, Vendeur vendeur) {
        Produit p = trouver(id);
        if (!p.getVendeur().getId().equals(vendeur.getId())) {
            throw new AccesRefuseException("Ce produit ne vous appartient pas.");
        }
        return p;
    }

    @Transactional
    public Produit creer(ProduitForm form, Vendeur vendeur, MultipartFile image) {
        Produit p = new Produit();
        p.setVendeur(vendeur);
        remplir(p, form);
        p.setCheminImage(fileStorage.enregistrer(image));
        produitRepository.save(p);
        journal.log("Création du produit « " + p.getNom() + " » (vendeur " + vendeur.getBoutique() + ")");
        return p;
    }

    @Transactional
    public void modifier(Long id, ProduitForm form, Vendeur vendeur, MultipartFile image) {
        Produit p = trouverPourVendeur(id, vendeur);
        remplir(p, form);
        String nouvelle = fileStorage.enregistrer(image);
        if (nouvelle != null) {
            fileStorage.supprimer(p.getCheminImage());
            p.setCheminImage(nouvelle);
        }
        journal.log("Modification du produit « " + p.getNom() + " »");
    }

    /** Supprime le produit, ou le retire seulement du catalogue s'il figure deja dans des commandes. */
    @Transactional
    public void supprimer(Long id, Vendeur vendeur) {
        Produit p = trouverPourVendeur(id, vendeur);
        if (ligneCommandeRepository.existsByProduitId(id)) {
            p.setActif(false);
            journal.log("Retrait du catalogue du produit « " + p.getNom() + " »");
        } else {
            fileStorage.supprimer(p.getCheminImage());
            produitRepository.delete(p);
            journal.log("Suppression du produit « " + p.getNom() + " »");
        }
    }

    private void remplir(Produit p, ProduitForm form) {
        p.setNom(form.getNom().trim());
        p.setDescription(form.getDescription());
        p.setPrix(form.getPrix());
        p.setStock(form.getStock());
        p.setCategorie(categorieService.trouver(form.getCategorieId()));
    }
}
