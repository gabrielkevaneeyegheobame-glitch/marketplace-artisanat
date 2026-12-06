package com.inptic.marketplace.controller;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.service.AvisService;
import com.inptic.marketplace.service.CategorieService;
import com.inptic.marketplace.service.ProduitService;
import com.inptic.marketplace.service.UtilisateurService;
import com.inptic.marketplace.util.UrlUtil;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogueController {

    private final ProduitService produitService;
    private final CategorieService categorieService;
    private final AvisService avisService;
    private final UtilisateurService utilisateurService;

    public CatalogueController(ProduitService produitService, CategorieService categorieService,
                               AvisService avisService, UtilisateurService utilisateurService) {
        this.produitService = produitService;
        this.categorieService = categorieService;
        this.avisService = avisService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping({"/", "/produits"})
    public String catalogue(@RequestParam(defaultValue = "") String q,
                            @RequestParam(required = false) Long categorie,
                            @RequestParam(defaultValue = "recent") String tri,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        Page<Produit> resultats = produitService.rechercher(q, categorie, tri, page, 8);
        model.addAttribute("page", resultats);
        model.addAttribute("categories", categorieService.lister());
        model.addAttribute("q", q);
        model.addAttribute("categorie", categorie);
        model.addAttribute("tri", tri);
        model.addAttribute("base", "/produits");
        model.addAttribute("qs", UrlUtil.queryString("q", q, "categorie", categorie, "tri", tri));
        return "catalogue";
    }

    @GetMapping("/produits/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Produit produit = produitService.trouverActif(id);
        boolean peutNoter = false;
        if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ACHETEUR"))) {
            Acheteur acheteur = utilisateurService.acheteurDe(authentication.getName());
            peutNoter = avisService.peutNoter(id, acheteur);
        }
        model.addAttribute("produit", produit);
        model.addAttribute("avisListe", avisService.avisDuProduit(id));
        model.addAttribute("moyenne", avisService.moyenne(id));
        model.addAttribute("peutNoter", peutNoter);
        return "produit-detail";
    }
}
