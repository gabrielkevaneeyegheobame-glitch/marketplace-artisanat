package com.inptic.marketplace.controller;

import com.inptic.marketplace.entity.Acheteur;
import com.inptic.marketplace.entity.Commande;
import com.inptic.marketplace.exception.BusinessException;
import com.inptic.marketplace.service.AvisService;
import com.inptic.marketplace.service.CommandeService;
import com.inptic.marketplace.service.UtilisateurService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Espace de l'acheteur : suivi de ses commandes et avis sur les produits livres. */
@Controller
public class CommandeController {

    private final CommandeService commandeService;
    private final AvisService avisService;
    private final UtilisateurService utilisateurService;

    public CommandeController(CommandeService commandeService, AvisService avisService,
                              UtilisateurService utilisateurService) {
        this.commandeService = commandeService;
        this.avisService = avisService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/commandes")
    public String liste(@RequestParam(defaultValue = "0") int page, Authentication authentication, Model model) {
        Acheteur acheteur = utilisateurService.acheteurDe(authentication.getName());
        Page<Commande> commandes = commandeService.commandesDeLAcheteur(acheteur, page);
        model.addAttribute("page", commandes);
        model.addAttribute("base", "/commandes");
        model.addAttribute("qs", "");
        return "commandes";
    }

    @GetMapping("/commandes/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Acheteur acheteur = utilisateurService.acheteurDe(authentication.getName());
        model.addAttribute("commande", commandeService.trouverPourAcheteur(id, acheteur));
        return "commande-detail";
    }

    @PostMapping("/avis")
    public String avis(@RequestParam Long produitId, @RequestParam int note,
                       @RequestParam(defaultValue = "") String commentaire,
                       Authentication authentication, RedirectAttributes ra) {
        Acheteur acheteur = utilisateurService.acheteurDe(authentication.getName());
        try {
            avisService.ajouter(produitId, acheteur, note, commentaire.trim());
            ra.addFlashAttribute("succes", "Merci pour votre avis !");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/produits/" + produitId;
    }
}
