package com.inptic.marketplace.controller;

import com.inptic.marketplace.dto.ProduitForm;
import com.inptic.marketplace.entity.Produit;
import com.inptic.marketplace.entity.StatutSousCommande;
import com.inptic.marketplace.entity.Vendeur;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.service.CategorieService;
import com.inptic.marketplace.service.CommandeService;
import com.inptic.marketplace.service.DashboardService;
import com.inptic.marketplace.service.ProduitService;
import com.inptic.marketplace.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Espace du vendeur : tableau de bord, produits (CRUD) et suivi de ses commandes. */
@Controller
@RequestMapping("/vendeur")
public class VendeurController {

    private final UtilisateurService utilisateurService;
    private final ProduitService produitService;
    private final CategorieService categorieService;
    private final CommandeService commandeService;
    private final DashboardService dashboardService;

    public VendeurController(UtilisateurService utilisateurService, ProduitService produitService,
                             CategorieService categorieService, CommandeService commandeService,
                             DashboardService dashboardService) {
        this.utilisateurService = utilisateurService;
        this.produitService = produitService;
        this.categorieService = categorieService;
        this.commandeService = commandeService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String tableauDeBord(Authentication auth, Model model) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        model.addAttribute("vendeur", vendeur);
        model.addAttribute("stats", dashboardService.statsVendeur(vendeur));
        return "vendeur/dashboard";
    }

    // ---------- Produits ----------

    @GetMapping("/produits")
    public String produits(@RequestParam(defaultValue = "0") int page, Authentication auth, Model model) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        model.addAttribute("page", produitService.listerDuVendeur(vendeur, page));
        model.addAttribute("base", "/vendeur/produits");
        model.addAttribute("qs", "");
        return "vendeur/produits";
    }

    @GetMapping("/produits/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("produitForm", new ProduitForm());
        preparerFormulaire(model, "Nouveau produit", "/vendeur/produits", null);
        return "vendeur/produit-form";
    }

    @PostMapping("/produits")
    public String creer(@Valid @ModelAttribute("produitForm") ProduitForm form, BindingResult result,
                        @RequestParam(value = "image", required = false) MultipartFile image,
                        Authentication auth, Model model, RedirectAttributes ra) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        if (!result.hasErrors()) {
            try {
                produitService.creer(form, vendeur, image);
                ra.addFlashAttribute("succes", "Produit créé.");
                return "redirect:/vendeur/produits";
            } catch (BusinessException e) {
                result.reject("produit", e.getMessage());
            }
        }
        preparerFormulaire(model, "Nouveau produit", "/vendeur/produits", null);
        return "vendeur/produit-form";
    }

    @GetMapping("/produits/{id}/modifier")
    public String modifier(@PathVariable Long id, Authentication auth, Model model) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        Produit p = produitService.trouverPourVendeur(id, vendeur);
        ProduitForm form = new ProduitForm();
        form.setNom(p.getNom());
        form.setDescription(p.getDescription());
        form.setPrix(p.getPrix());
        form.setStock(p.getStock());
        form.setCategorieId(p.getCategorie().getId());
        model.addAttribute("produitForm", form);
        preparerFormulaire(model, "Modifier le produit", "/vendeur/produits/" + id + "/modifier", p);
        return "vendeur/produit-form";
    }

    @PostMapping("/produits/{id}/modifier")
    public String enregistrerModification(@PathVariable Long id, @Valid @ModelAttribute("produitForm") ProduitForm form,
                                          BindingResult result,
                                          @RequestParam(value = "image", required = false) MultipartFile image,
                                          Authentication auth, Model model, RedirectAttributes ra) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        if (!result.hasErrors()) {
            try {
                produitService.modifier(id, form, vendeur, image);
                ra.addFlashAttribute("succes", "Produit modifié.");
                return "redirect:/vendeur/produits";
            } catch (BusinessException e) {
                result.reject("produit", e.getMessage());
            }
        }
        preparerFormulaire(model, "Modifier le produit", "/vendeur/produits/" + id + "/modifier",
                produitService.trouverPourVendeur(id, vendeur));
        return "vendeur/produit-form";
    }

    @PostMapping("/produits/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        produitService.supprimer(id, vendeur);
        ra.addFlashAttribute("succes", "Produit supprimé du catalogue.");
        return "redirect:/vendeur/produits";
    }

    // ---------- Commandes ----------

    @GetMapping("/commandes")
    public String commandes(@RequestParam(defaultValue = "0") int page, Authentication auth, Model model) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        model.addAttribute("page", commandeService.commandesDuVendeur(vendeur, page));
        model.addAttribute("base", "/vendeur/commandes");
        model.addAttribute("qs", "");
        return "vendeur/commandes";
    }

    @PostMapping("/commandes/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutSousCommande statut,
                                Authentication auth, RedirectAttributes ra) {
        Vendeur vendeur = utilisateurService.vendeurDe(auth.getName());
        try {
            commandeService.changerStatut(id, vendeur, statut);
            ra.addFlashAttribute("succes", "Statut mis à jour.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/vendeur/commandes";
    }

    private void preparerFormulaire(Model model, String titre, String action, Produit produit) {
        model.addAttribute("titreFormulaire", titre);
        model.addAttribute("action", action);
        model.addAttribute("produit", produit);
        model.addAttribute("categories", categorieService.lister());
    }
}
