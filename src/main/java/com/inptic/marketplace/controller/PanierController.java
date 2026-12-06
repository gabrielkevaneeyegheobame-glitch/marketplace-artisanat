package com.inptic.marketplace.controller;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Commande;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.service.CommandeService;
import com.inptic.marketplace.service.PanierService;
import com.inptic.marketplace.service.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/panier")
public class PanierController {

    private final PanierService panierService;
    private final CommandeService commandeService;
    private final UtilisateurService utilisateurService;

    public PanierController(PanierService panierService, CommandeService commandeService,
                            UtilisateurService utilisateurService) {
        this.panierService = panierService;
        this.commandeService = commandeService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String voir(Model model) {
        model.addAttribute("lignes", panierService.lignes());
        model.addAttribute("total", panierService.total());
        model.addAttribute("modes", CommandeService.MODES_PAIEMENT);
        return "panier";
    }

    @PostMapping("/ajouter")
    public String ajouter(@RequestParam Long produitId, @RequestParam(defaultValue = "1") int quantite,
                          RedirectAttributes ra) {
        try {
            panierService.ajouter(produitId, quantite);
            ra.addFlashAttribute("succes", "Produit ajouté au panier.");
            return "redirect:/panier";
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/produits/" + produitId;
        }
    }

    @PostMapping("/modifier")
    public String modifier(@RequestParam Long produitId, @RequestParam int quantite, RedirectAttributes ra) {
        try {
            panierService.modifier(produitId, quantite);
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/panier";
    }

    @PostMapping("/retirer/{produitId}")
    public String retirer(@PathVariable Long produitId) {
        panierService.retirer(produitId);
        return "redirect:/panier";
    }

    @PostMapping("/commander")
    public String commander(@RequestParam String modePaiement, Authentication authentication, RedirectAttributes ra) {
        Acheteur acheteur = utilisateurService.acheteurDe(authentication.getName());
        try {
            Commande commande = commandeService.passerCommande(acheteur, panierService.contenu(), modePaiement);
            panierService.vider();
            ra.addFlashAttribute("succes", "Paiement accepté. Votre commande a été enregistrée.");
            return "redirect:/commandes/" + commande.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/panier";
        }
    }
}
